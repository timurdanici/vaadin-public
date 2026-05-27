package com.example.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "bug_attachments")
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor
public class BugAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bug_id", nullable = false)
    private Bug bug;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileType; // SCREENSHOT, LOG, PDF, OTHER

    @Column(nullable = false)
    private String filePath; // путь к файлу на диске

    @Column(nullable = false)
    private Long fileSize; // размер файла в байтах

    @ManyToOne
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    @Column(length = 500)
    private String description; // описание файла

    public BugAttachment(Bug bug, String fileName, String fileType, String filePath, Long fileSize, User uploadedBy) {
        this.bug = bug;
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.uploadedBy = uploadedBy;
    }
}

