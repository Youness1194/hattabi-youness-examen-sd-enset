package ma.enset.bank.transfer;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    public String id;
    public String beneficiaryId, sourceRib, description;
    public BigDecimal amount;
    @Column(name = "transfer_date")
    public String date;
    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type")
    public Api.TransferType type;
    @Enumerated(EnumType.STRING)
    public Api.TransferStatus status;
}