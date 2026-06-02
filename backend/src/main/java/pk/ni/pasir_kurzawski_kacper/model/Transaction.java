package pk.ni.pasir_kurzawski_kacper.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * Klasa encji reprezentująca transakcję w systemie.
 */
@Entity // Informuje Springa, że klasa ma być mapowana na tabelę w bazie danych [cite: 723]
@Getter
@Setter
@NoArgsConstructor // Wymagany przez JPA pusty konstruktor
@AllArgsConstructor
@Table(name = "transactions") // Nazwa tabeli ustawiona na "transactions", aby uniknąć słów zastrzeżonych [cite: 711, 724]
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Automatyczna inkrementacja ID przez bazę [cite: 714, 730]
    private Long id;

    private Double amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private String tags;
    private String notes;
    private LocalDateTime timestamp = LocalDateTime.now();

    @ManyToOne // Relacja wiele-do-jednego: wielu transakcjom odpowiada jeden użytkownik [cite: 974]
    @JoinColumn(name = "user_id") // Definicja kolumny klucza obcego [cite: 975]
    private User user;

    public Transaction(Double amount, TransactionType type, String tags, String notes, User user) {
        this.amount = amount; // [cite: 980]
        this.type = type; // [cite: 981]
        this.tags = tags; // [cite: 982]
        this.notes = notes; // [cite: 983]
        this.user = user; // Przypisanie transakcji do konkretnego użytkownika [cite: 984]
        this.timestamp = LocalDateTime.now(); // [cite: 985]
    }
}