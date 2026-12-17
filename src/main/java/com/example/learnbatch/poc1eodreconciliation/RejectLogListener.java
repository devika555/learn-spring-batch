package com.example.learnbatch.poc1eodreconciliation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class RejectLogListener implements SkipListener<RawTradeDto, ReconResult> {

    // dedicated logger, routed to its own file in logback-spring.xml
    private static final Logger REJECTS = LoggerFactory.getLogger("reject.log");

    private final int partitionIndex;

    public RejectLogListener(@Value("#{stepExecutionContext['partitionIndex']}") int partitionIndex) {
        this.partitionIndex = partitionIndex;
    }

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException e) {
            REJECTS.warn("phase=READ partition={} sliceLine={} reason=\"{}\" raw=[{}]",
                    partitionIndex, e.getLineNumber(), rootMessage(e), e.getInput());
        } else {
            REJECTS.warn("phase=READ partition={} reason=\"{}\"", partitionIndex, rootMessage(t));
        }
    }

    @Override
    public void onSkipInProcess(RawTradeDto item, Throwable t) {
        REJECTS.warn("phase=PROCESS partition={} tradeId={} reason=\"{}\" item={}",
                partitionIndex, item.tradeId(), rootMessage(t), item);
    }

    @Override
    public void onSkipInWrite(ReconResult item, Throwable t) {
        REJECTS.warn("phase=WRITE partition={} tradeId={} reason=\"{}\" item={}",
                partitionIndex, item.tradeId(), rootMessage(t), item);
    }

    private static String rootMessage(Throwable t) {
        Throwable root = t;
        while (root.getCause() != null && root.getCause() != root) root = root.getCause();
        String msg = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
        return msg.replace('\n', ' ');
    }
}