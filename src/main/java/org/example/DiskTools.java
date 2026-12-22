package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;

import java.io.File;

public class DiskTools {

    private static final Logger log = LoggerFactory.getLogger(DiskTools.class);

    @Tool(description = "Retrieve the free space on disk in bytes")
    public String getFreeDiskSpace() {
        File file = new File(".");
        return Long.toString(file.getFreeSpace());
    }

    @Tool(description = "Retrieve the total space on disk in bytes")
    public String getTotalDiskSpace() {
        File file = new File(".");
        return Long.toString(file.getTotalSpace());
    }
}
