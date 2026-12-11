package ru.lipa.publication.dto;

import jakarta.persistence.*;

import lombok.*;

import ru.lipa.sources.publication.model.Stage;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Change {
    private Stage status;
}
