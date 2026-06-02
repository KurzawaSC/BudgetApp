package pk.ni.pasir_kurzawski_kacper.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "debts")
public class Debt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double amount;
    private String title;
    @ManyToOne
    @JoinColumn(name = "debtor_id")
    private User debtor;
    @ManyToOne
    @JoinColumn(name = "creditor_id")
    private User creditor;
    @ManyToOne
    @JoinColumn(name = "group_id")
    private Group group;

    private boolean markedAsPaid = false;
    private boolean confirmedByCreditor = false;
    private boolean paidByDebtor = false;

    public String getTitle() { return title != null ? title : "Brak opisu"; }
}