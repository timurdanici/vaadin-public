package com.example.service;

import com.example.model.Bug;
import com.example.model.BugAttachment;
import com.example.model.User;
import com.example.repository.BugAttachmentRepository;
import com.vaadin.flow.component.icon.VaadinIcon;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BugAttachmentService {

    private final BugAttachmentRepository attachmentRepository;
    private final UserService userService;

    @Value("${file.upload.dir:uploads/bugs}")
    private String uploadDir;

    public BugAttachment uploadAttachment(Bug bug, InputStream fileContent, String fileName, String fileType, long fileSize, String description) throws IOException {
        // Создаём директорию, если её нет
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);

        // Генерируем уникальное имя файла
        String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;
        Path filePath = uploadPath.resolve(uniqueFileName);

        // Сохраняем файл на диск
        Files.copy(fileContent, filePath);

        BugAttachment attachment = new BugAttachment(
                bug,
                fileName,
                fileType,
                filePath.toString(),
                fileSize,
                userService.getCurrentUser()
        );
        attachment.setDescription(description);

        return attachmentRepository.save(attachment);
    }

    public BugAttachment getAttachment(Long attachmentId) {
        return attachmentRepository.findById(attachmentId).orElse(null);
    }

    public List<BugAttachment> getAttachmentsByBug(Bug bug) {
        return attachmentRepository.findByBug(bug);
    }

    public List<BugAttachment> getAttachmentsByBugId(Long bugId) {
        return attachmentRepository.findByBugId(bugId);
    }

    public void deleteAttachment(Long attachmentId) throws IOException {
        BugAttachment attachment = attachmentRepository.findById(attachmentId).orElse(null);
        if (attachment != null) {
            try {
                Files.deleteIfExists(Paths.get(attachment.getFilePath()));
            } catch (IOException e) {
                e.printStackTrace();
            }
            attachmentRepository.deleteById(attachmentId);
        }
    }

    public void deleteAttachmentsByBug(Bug bug) throws IOException {
        List<BugAttachment> attachments = attachmentRepository.findByBug(bug);
        for (BugAttachment attachment : attachments) {
            deleteAttachment(attachment.getId());
        }
    }

    public InputStream getFileContent(BugAttachment attachment) throws IOException {
        return Files.newInputStream(Paths.get(attachment.getFilePath()));
    }

    public VaadinIcon getFileTypeIcon(String fileType) {
        if (fileType == null) {
            return VaadinIcon.PAPERCLIP;
        }

        return switch (fileType.toUpperCase()) {
            case "SCREENSHOT" -> VaadinIcon.CAMERA;
            case "LOG" -> VaadinIcon.FILE_TEXT;
            case "PDF" -> VaadinIcon.FILE_PRESENTATION;
            default -> VaadinIcon.PAPERCLIP;
        };
    }

    public String formatFileSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}

