package com.example.ui.component;

import com.example.model.Bug;
import com.example.model.BugAttachment;
import com.example.presenter.BugPresenter;
import com.example.service.BugAttachmentService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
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
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;

@UIScope
@SpringComponent
public class AttachmentsComponent extends VerticalLayout {

    private final BugPresenter bugPresenter;

    private Bug currentBug;

    private final VerticalLayout attachmentsList = new VerticalLayout();

    private Runnable onAttachmentChange;

    public AttachmentsComponent(BugPresenter bugPresenter) {

        this.bugPresenter =bugPresenter;

        this.onAttachmentChange = () -> {};

        setHeight(null);
        setWidthFull();
        setPadding(false);
        setSpacing(true);

        Span title = new Span("Attachments");

        title.addClassNames(
                LumoUtility.FontWeight.BOLD,
                LumoUtility.FontSize.LARGE
        );

        FileBuffer buffer = new FileBuffer();

        Upload upload = new Upload(buffer);

        upload.setAcceptedFileTypes(
                "image/png",
                "image/jpeg",
                "image/gif",
                "text/plain",
                "application/pdf"
        );

        upload.setMaxFileSize(10 * 1024 * 1024);

        upload.setUploadButton(
                new Button("Upload File")
        );

        TextArea description = new TextArea("Description");

        description.setPlaceholder(
                "Add description for this file..."
        );

        description.setHeight("60px");

        upload.addSucceededListener(event -> {

            if (currentBug == null) {

                Notification.show(
                        "Please select a bug first"
                );

                return;
            }

            try {

                String fileName = event.getFileName();

                String fileType = detectFileType(fileName);

                var file = buffer.getFileData().getFile();

                long fileSize = file.length();

                BugAttachment attachment =
                        bugPresenter.uploadAttachment(
                                currentBug,
                                Files.newInputStream(file.toPath()),
                                fileName,
                                fileType,
                                fileSize,
                                description.getValue()
                        );

                Notification.show(
                        "File uploaded successfully"
                );

                description.clear();

                refreshAttachments();

                onAttachmentChange.run();

            } catch (IOException e) {

                Notification.show(
                        "Error uploading file: "
                                + e.getMessage()
                );

                e.printStackTrace();
            }
        });

        upload.addFailedListener(event ->
                Notification.show(
                        "Upload failed: "
                                + event.getReason()
                )
        );

        HorizontalLayout uploadLayout =
                new HorizontalLayout(upload);

        uploadLayout.setWidthFull();

        add(
                title,
                uploadLayout,
                description,
                attachmentsList
        );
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

        if (currentBug == null
                || currentBug.getId() == null) {

            return;
        }

        List<BugAttachment> attachments =
                bugPresenter.getAttachmentsByBugId(
                        currentBug.getId()
                );

        if (attachments.isEmpty()) {

            attachmentsList.add(
                    new Span("No attachments")
            );

            return;
        }

        for (BugAttachment attachment : attachments) {

            attachmentsList.add(
                    createAttachmentCard(attachment)
            );
        }
    }

    private Component createAttachmentCard(
            BugAttachment attachment
    ) {

        Div card = new Div();

        card.setWidthFull();

        card.addClassName("attachment-card");

        card.getStyle()
                .set(
                        "border",
                        "1px solid var(--lumo-contrast-10pct)"
                )
                .set("border-radius", "8px")
                .set("padding", "12px")
                .set(
                        "background-color",
                        "var(--lumo-base-color)"
                );

        HorizontalLayout fileInfo =
                new HorizontalLayout();

        fileInfo.setAlignItems(Alignment.CENTER);

        fileInfo.setWidthFull();

        VaadinIcon icon =
                bugPresenter.getFileTypeIcon(
                        attachment.getFileType()
                );

        Icon fileIcon = icon.create();

        fileIcon.setSize("20px");

        VerticalLayout fileDetails =
                new VerticalLayout();

        fileDetails.setPadding(false);

        fileDetails.setSpacing(false);

        Span fileName =
                new Span(attachment.getFileName());

        fileName.getStyle()
                .set("font-weight", "600");

        Paragraph fileMetadata =
                new Paragraph(
                        String.format(
                                "%s • %s • %s",
                                attachment.getFileType(),
                                bugPresenter.formatFileSize(
                                        attachment.getFileSize()
                                ),
                                attachment.getUploadedAt().format(
                                        DateTimeFormatter.ofPattern(
                                                "dd.MM.yyyy HH:mm"
                                        )
                                )
                        )
                );

        fileMetadata.getStyle()
                .set("font-size", "12px")
                .set(
                        "color",
                        "var(--lumo-secondary-text-color)"
                );

        fileDetails.add(fileName, fileMetadata);

        fileInfo.add(fileIcon, fileDetails);

        fileInfo.setFlexGrow(1, fileDetails);

        HorizontalLayout actions =
                new HorizontalLayout();

        actions.setSpacing(true);

        Button downloadBtn =
                new Button(
                        "Download",
                        new Icon(VaadinIcon.DOWNLOAD)
                );

        downloadBtn.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_SMALL
        );

        downloadBtn.addClickListener(
                e -> downloadFile(attachment)
        );

        Button deleteBtn =
                new Button(
                        new Icon(VaadinIcon.TRASH)
                );

        deleteBtn.addThemeVariants(
                ButtonVariant.LUMO_ICON,
                ButtonVariant.LUMO_ERROR,
                ButtonVariant.LUMO_SMALL
        );

        deleteBtn.addClickListener(
                e -> deleteAttachment(attachment)
        );

        actions.add(downloadBtn, deleteBtn);

        card.add(fileInfo);

        /*
         * IMAGE PREVIEW
         */

        if (attachment.getFileType()
                .equalsIgnoreCase("SCREENSHOT")) {

            try {

                StreamResource resource =
                        new StreamResource(
                                attachment.getFileName(),
                                () -> {
                                    try {
                                        return bugPresenter
                                                .getFileContent(
                                                        attachment
                                                );
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                        );

                Image preview =
                        new Image(resource, "preview");

                preview.setWidth("220px");

                preview.getStyle()
                        .set("margin-top", "10px")
                        .set("border-radius", "8px")
                        .set(
                                "cursor",
                                "pointer"
                        )
                        .set(
                                "border",
                                "1px solid var(--lumo-contrast-10pct)"
                        );

                preview.addClickListener(
                        e -> openImageDialog(
                                attachment
                        )
                );

                card.add(preview);

            } catch (Exception e) {

                e.printStackTrace();
            }
        }

        /*
         * DESCRIPTION
         */

        if (attachment.getDescription() != null
                && !attachment.getDescription().isEmpty()) {

            Paragraph description =
                    new Paragraph(
                            attachment.getDescription()
                    );

            description.getStyle()
                    .set("font-size", "12px")
                    .set("margin-top", "8px");

            card.add(description);
        }

        card.add(actions);

        return card;
    }

    private void openImageDialog(
            BugAttachment attachment
    ) {

        Dialog dialog = new Dialog();

        dialog.setWidth("80vw");

        dialog.setHeight("90vh");

        dialog.setModal(true);

        dialog.setDraggable(false);

        dialog.setResizable(true);

        try {

            StreamResource resource =
                    new StreamResource(
                            attachment.getFileName(),
                            () -> {
                                try {
                                    return bugPresenter
                                            .getFileContent(
                                                    attachment
                                            );
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                    );

            Image image =
                    new Image(resource, "full-image");

            image.setSizeFull();

            image.getStyle()
                    .set("object-fit", "contain");

            dialog.add(image);

            dialog.open();

        } catch (Exception e) {

            Notification.show(
                    "Failed to open image"
            );

            e.printStackTrace();
        }
    }

    private String detectFileType(String fileName) {

        String lower = fileName.toLowerCase();

        if (lower.matches(".*\\.(png|jpg|jpeg|gif)$")) {
            return "SCREENSHOT";
        }

        if (lower.matches(".*\\.(log|txt)$")) {
            return "LOG";
        }

        if (lower.matches(".*\\.pdf$")) {
            return "PDF";
        }

        return "OTHER";
    }

    private void downloadFile(BugAttachment attachment) {

        try {

            Notification.show(
                    "Download feature will be implemented with a file download controller"
            );

        } catch (Exception e) {

            Notification.show(
                    "Error downloading file: "
                            + e.getMessage()
            );
        }
    }

    private void deleteAttachment(
            BugAttachment attachment
    ) {

        Dialog confirmDialog = new Dialog();

        confirmDialog.setHeaderTitle(
                "Confirm Deletion"
        );

        confirmDialog.add(
                new Paragraph(
                        "Are you sure you want to delete this attachment?"
                )
        );

        Button confirmBtn =
                new Button(
                        "Delete",
                        e -> {
                            try {

                                bugPresenter
                                        .deleteAttachment(
                                                attachment.getId()
                                        );

                                Notification.show(
                                        "Attachment deleted"
                                );

                                confirmDialog.close();

                                refreshAttachments();

                                onAttachmentChange.run();

                            } catch (IOException ex) {

                                Notification.show(
                                        "Error deleting attachment: "
                                                + ex.getMessage()
                                );
                            }
                        }
                );

        confirmBtn.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_ERROR
        );

        Button cancelBtn =
                new Button(
                        "Cancel",
                        e -> confirmDialog.close()
                );

        cancelBtn.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        confirmDialog.getFooter()
                .add(confirmBtn, cancelBtn);

        confirmDialog.open();
    }
}

