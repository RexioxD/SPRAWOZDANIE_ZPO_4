package com.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Integer studentId;

    @NotBlank(message = "Imię studenta jest wymagane")
    @Size(min = 2, max = 50, message = "Imię musi mieć od 2 do 50 znaków")
    @Column(nullable = false, length = 50)
    private String imie;

    @NotBlank(message = "Nazwisko studenta jest wymagane")
    @Size(min = 2, max = 100, message = "Nazwisko musi mieć od 2 do 100 znaków")
    @Column(nullable = false, length = 100)
    private String nazwisko;

    @NotBlank(message = "Numer indeksu jest wymagany")
    @Size(min = 4, max = 20, message = "Numer indeksu musi mieć od 4 do 20 znaków")
    @Column(name = "nr_indeksu", nullable = false, unique = true, length = 20)
    private String nrIndeksu;

    @Email(message = "Email musi być poprawnym adresem email")
    @Size(max = 100, message = "Email może mieć maksymalnie 100 znaków")
    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    @Builder.Default
    private Boolean stacjonarny = true;

    @ManyToMany(mappedBy = "studenci")
    @JsonIgnoreProperties("studenci")
    private Set<Projekt> projekty;
}
