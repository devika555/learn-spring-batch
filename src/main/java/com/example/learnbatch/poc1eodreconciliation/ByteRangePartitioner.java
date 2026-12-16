package com.example.learnbatch.poc1eodreconciliation;


import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.infrastructure.item.ExecutionContext;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Map;

public class ByteRangePartitioner implements Partitioner {

    private final File file;

    public ByteRangePartitioner(File file) {
        this.file = file;
    }

    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        Map<String, ExecutionContext> partitions = new HashMap<>();
        long fileSize = file.length();
        if (fileSize == 0) {
            return partitions;
        }

        long targetChunkSize = fileSize / gridSize;
        long currentStart = 0;

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            for (int i = 0; i < gridSize && currentStart < fileSize; i++) {
                ExecutionContext context = new ExecutionContext();
                long tentativeEnd = (i == gridSize - 1) ? fileSize : Math.min(currentStart + targetChunkSize, fileSize);

                // Snap tentativeEnd forward to the end of the current line (\n)
                long alignedEnd = findNextNewline(raf, tentativeEnd, fileSize);

                context.putString("filePath", file.getAbsolutePath());
                context.putLong("startByte", currentStart);
                context.putLong("endByte", alignedEnd);
                context.putString("skipHeader", i == 0 ? "true" : "false");
                context.putInt("partitionIndex", i);

                partitions.put("partition-" + i, context);
                currentStart = alignedEnd;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to partition file: " + file.getAbsolutePath(), e);
        }

        return partitions;
    }

    private long findNextNewline(RandomAccessFile raf, long offset, long fileSize) throws IOException {
        if (offset >= fileSize) {
            return fileSize;
        }
        raf.seek(offset);
        int b;
        while ((b = raf.read()) != -1) {
            if (b == '\n') {
                return raf.getFilePointer(); // Position immediately after '\n'
            }
        }
        return fileSize;
    }
}
