package in.strikes.tms.document.dto;

import org.springframework.core.io.Resource;

public record DocumentDownload(
        Resource resource,
        String originalFileName,
        String contentType
) {}
