package ru.lipa.publication.dto;

import jakarta.persistence.*;

import lombok.*;

import ru.lipa.sources.publication.model.Stage;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Progress {
    private UUID id;
    private Stage status;
}
