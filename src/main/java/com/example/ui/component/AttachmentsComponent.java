package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.BugAttachment;
import com.example.service.BugAttachmentService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.FileBuffer;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.io.IOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;

@org.springframework.stereotype.Component
public class AttachmentsComponent extends VerticalLayout {

    private final BugAttachmentService attachmentService;
    private Bug currentBug;
    private final VerticalLayout attachmentsList = new VerticalLayout();
    private Runnable onAttachmentChange;

    public AttachmentsComponent(BugAttachmentService attachmentService) {
        this.attachmentService = attachmentService;
        this.onAttachmentChange = () -> {};

        setHeight(null);
        setWidthFull();
        setPadding(false);
        setSpacing(true);

        // Заголовок
        Span title = new Span("Attachments");
        title.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.LARGE);

        // Upload компонент
        FileBuffer buffer = new FileBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "text/plain", "application/pdf");
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setUploadButton(new Button("Upload File"));

        // Описание файла
        TextArea description = new TextArea("Description");
        description.setPlaceholder("Add description for this file...");
        description.setHeight("60px");

        upload.addSucceededListener(event -> {
            if (currentBug == null) {
                Notification.show("Please select a bug first");
                return;
            }

            try {
                String fileName = event.getFileName();
                String fileType = detectFileType(fileName);

                // Получаем файл из buffer
                var file = buffer.getFileData().getFile();
                long fileSize = file.length();

                BugAttachment attachment = attachmentService.uploadAttachment(
                        currentBug,
                        Files.newInputStream(file.toPath()),
                        fileName,
                        fileType,
                        fileSize,
                        description.getValue()
                );

                Notification.show("File uploaded successfully");
                description.clear();
                refreshAttachments();
                onAttachmentChange.run();
            } catch (IOException e) {
                Notification.show("Error uploading file: " + e.getMessage());
                e.printStackTrace();
            }
        });

        upload.addFailedListener(event ->
                Notification.show("Upload failed: " + event.getReason())
        );

        HorizontalLayout uploadLayout = new HorizontalLayout(upload);
        uploadLayout.setWidthFull();

        add(title, uploadLayout, description, attachmentsList);
    }

    public void setBug(Bug bug) {
        this.currentBug = bug;
        refreshAttachments();
    }

    public void setOnAttachmentChange(Runnable callback) {
        this.onAttachmentChange = callback;
    }

    private void refreshAttachments() {
        attachmentsList.removeAll();

        if (currentBug == null || currentBug.getId() == null) {
            return;
        }

        List<BugAttachment> attachments = attachmentService.getAttachmentsByBugId(currentBug.getId());

        if (attachments.isEmpty()) {
            attachmentsList.add(new Span("No attachments"));
            return;
        }

        for (BugAttachment attachment : attachments) {
            attachmentsList.add(createAttachmentCard(attachment));
        }
    }

    private Component createAttachmentCard(BugAttachment attachment) {
        Div card = new Div();
        card.setWidthFull();
        card.addClassName("attachment-card");
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "8px")
                .set("padding", "12px")
                .set("background-color", "var(--lumo-base-color)");

        // Файловая информация
        HorizontalLayout fileInfo = new HorizontalLayout();
        fileInfo.setAlignItems(Alignment.CENTER);
        fileInfo.setWidthFull();

        String icon = attachmentService.getFileTypeIcon(attachment.getFileType());
        Span fileIcon = new Span(icon);
        fileIcon.getStyle().set("font-size", "20px");

        VerticalLayout fileDetails = new VerticalLayout();
        fileDetails.setPadding(false);
        fileDetails.setSpacing(false);

        Span fileName = new Span(attachment.getFileName());
        fileName.getStyle().set("font-weight", "600");

        Paragraph fileMetadata = new Paragraph(
                String.format("%s • %s • %s",
                        attachment.getFileType(),
                        attachmentService.formatFileSize(attachment.getFileSize()),
                        attachment.getUploadedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                )
        );
        fileMetadata.getStyle().set("font-size", "12px").set("color", "var(--lumo-secondary-text-color)");

        fileDetails.add(fileName, fileMetadata);

        fileInfo.add(fileIcon, fileDetails);
        fileInfo.setFlexGrow(1, fileDetails);

        // Кнопки действий
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        Button downloadBtn = new Button("Download", new Icon(VaadinIcon.DOWNLOAD));
        downloadBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        downloadBtn.addClickListener(e -> downloadFile(attachment));

        Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
        deleteBtn.addClickListener(e -> deleteAttachment(attachment));

        actions.add(downloadBtn, deleteBtn);

        // Описание
        if (attachment.getDescription() != null && !attachment.getDescription().isEmpty()) {
            Paragraph description = new Paragraph(attachment.getDescription());
            description.getStyle().set("font-size", "12px").set("margin-top", "8px");
            card.add(fileInfo, description, actions);
        } else {
            card.add(fileInfo, actions);
        }

        return card;
    }

    private String detectFileType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.matches(".*\\.(png|jpg|jpeg|gif)$")) return "SCREENSHOT";
        if (lower.matches(".*\\.(log|txt)$")) return "LOG";
        if (lower.matches(".*\\.pdf$")) return "PDF";
        return "OTHER";
    }

    private void downloadFile(BugAttachment attachment) {
        try {
            // В реальном приложении нужен контролер для скачивания
            Notification.show("Download feature will be implemented with a file download controller");
        } catch (Exception e) {
            Notification.show("Error downloading file: " + e.getMessage());
        }
    }

    private void deleteAttachment(BugAttachment attachment) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Deletion");
        confirmDialog.add(new Paragraph("Are you sure you want to delete this attachment?"));

        Button confirmBtn = new Button("Delete", e -> {
            try {
                attachmentService.deleteAttachment(attachment.getId());
                Notification.show("Attachment deleted");
                confirmDialog.close();
                refreshAttachments();
                onAttachmentChange.run();
            } catch (IOException ex) {
                Notification.show("Error deleting attachment: " + ex.getMessage());
            }
        });
        confirmBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelBtn = new Button("Cancel", e -> confirmDialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        confirmDialog.getFooter().add(confirmBtn, cancelBtn);
        confirmDialog.open();
    }
}
