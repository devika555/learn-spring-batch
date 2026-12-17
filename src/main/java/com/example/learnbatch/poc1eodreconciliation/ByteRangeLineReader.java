package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.LineTokenizer;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;


public class ByteRangeLineReader implements ItemStreamReader<RawTradeDto> {

    private static final String OFFSET_KEY = "recon.offset";

    private final Path file;
    private final long alignedStart;
    private final long alignedEnd;
    private final boolean skipHeader;
    private final LineTokenizer tokenizer;
    private final FieldSetMapper<RawTradeDto> mapper;

    private FileChannel channel;
    private InputStream in;
    private long position;      // offset of the next unread line, counted by us
    private int lineNumber;     // relative to the slice, for error messages

    public ByteRangeLineReader(Path file, long alignedStart, long alignedEnd, boolean skipHeader,
                               LineTokenizer tokenizer, FieldSetMapper<RawTradeDto> mapper) {
        this.file = file;
        this.alignedStart = alignedStart;
        this.alignedEnd = alignedEnd;
        this.skipHeader = skipHeader;
        this.tokenizer = tokenizer;
        this.mapper = mapper;
    }

    @Override
    public void open(ExecutionContext ctx) {
        try {
            channel = FileChannel.open(file, StandardOpenOption.READ);
            boolean restart = ctx.containsKey(OFFSET_KEY);
            position = restart ? ctx.getLong(OFFSET_KEY) : alignedStart;
            channel.position(position);
            in = new BufferedInputStream(Channels.newInputStream(channel), 64 * 1024);
            if (!restart && skipHeader) {
                readRawLine();                       // header: consumed and position advanced
            }
        } catch (IOException e) {
            throw new ItemStreamException("Cannot open " + file, e);
        }
    }

    @Override
    public RawTradeDto read() throws IOException {
        if (position >= alignedEnd) return null;
        String line = readRawLine();                 // position is advanced BEFORE parsing
        if (line == null) return null;
        lineNumber++;
        try {
            return mapper.mapFieldSet(tokenizer.tokenize(line));
        } catch (Exception e) {
            // skippable via .skip(FlatFileParseException.class)
            throw new FlatFileParseException("Parse error in slice at line " + lineNumber, e, line, lineNumber);
        }
    }

    @Override
    public void update(ExecutionContext ctx) {
        ctx.putLong(OFFSET_KEY, position);           // persisted with each chunk commit
    }

    @Override
    public void close() {
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        try { if (channel != null) channel.close(); } catch (IOException ignored) {}
    }

    private String readRawLine() throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream(128);
        int b, consumed = 0;
        while ((b = in.read()) != -1) {
            consumed++;
            if (b == '\n') break;
            buf.write(b);
        }
        if (consumed == 0) return null;
        position += consumed;                        // includes \n and any \r
        byte[] bytes = buf.toByteArray();
        int len = bytes.length;
        if (len > 0 && bytes[len - 1] == '\r') len--;
        return new String(bytes, 0, len, StandardCharsets.UTF_8);
    }
}