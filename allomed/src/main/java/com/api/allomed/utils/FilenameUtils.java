package com.api.allomed.utils;

public class FilenameUtils {

    public static String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        String ext = (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1).toLowerCase();
        return getType(ext);
    }

    public static String getType(String ext) {
        return switch (ext.toLowerCase()) {
            // Images
            case "jpg", "jpeg", "png", "gif", "bmp", "tiff", "webp", "svg" -> "image";
            // Videos
            case "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm" -> "video";
            // Audio
            case "mp3", "wav", "aac", "flac", "ogg", "m4a" -> "audio";
            // PDF
            case "pdf" -> "pdf";
            // Word
            case "doc", "docx", "odt" -> "word";
            // Excel
            case "xls", "xlsx", "ods" -> "excel";
            // PowerPoint
            case "ppt", "pptx", "odp" -> "presentation";
            // Archives
            case "zip", "rar", "7z", "tar", "gz" -> "archive";
            // Code
            case "java", "py", "js", "ts", "html", "css", "cpp", "c", "cs", "php", "json", "xml", "sql" -> "code";
            // Text
            case "txt", "md", "rtf" -> "text";
            // Default
            default -> "file";
        };
    }
    
}
