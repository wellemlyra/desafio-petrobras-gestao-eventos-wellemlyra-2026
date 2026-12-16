package br.com.desafio.gestaoeventos.event.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.Objects;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Evento da agenda. As consultas da aplicação não enxergam linhas marcadas como removidas.
 */
@Entity
@Table(name = "events")
@SQLRestriction("deleted = false")
@EntityListeners(AuditingEntityListener.class)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(name = "event_date_time", nullable = false)
    private LocalDateTime eventDateTime;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(nullable = false)
    private boolean deleted;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Event() {
    }

    public static Event schedule(String title, String description, LocalDateTime eventDateTime, String location) {
        Event event = new Event();
        event.title = requiredText(title, "Informe o título.");
        event.description = optionalText(description);
        event.eventDateTime = Objects.requireNonNull(eventDateTime, "Informe a data e a hora.");
        event.location = requiredText(location, "Informe o local.");
        event.deleted = false;
        return event;
    }

    public void changeDetails(String title, String description, LocalDateTime eventDateTime, String location) {
        this.title = requiredText(title, "Informe o título.");
        this.description = optionalText(description);
        this.eventDateTime = Objects.requireNonNull(eventDateTime, "Informe a data e a hora.");
        this.location = requiredText(location, "Informe o local.");
    }

    public void markDeleted(LocalDateTime when) {
        if (deleted) {
            return;
        }
        deleted = true;
        deletedAt = Objects.requireNonNull(when, "Informe a data da remoção.");
    }

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }

    public String getLocation() {
        return location;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private static String requiredText(String value, String message) {
        String normalized = optionalText(value);
        if (normalized == null) {
            throw new InvalidEventException(message);
        }
        return normalized;
    }

    private static String optionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
