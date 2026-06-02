package pk.ni.pasir_kurzawski_kacper.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import pk.ni.pasir_kurzawski_kacper.dto.GroupTransactionDTO;
import pk.ni.pasir_kurzawski_kacper.model.*;
import pk.ni.pasir_kurzawski_kacper.repository.GroupRepository;
import pk.ni.pasir_kurzawski_kacper.repository.TransactionRepository;

import java.util.List;

@Service
public class GroupTransactionService {
    private final GroupRepository groupRepository;
    private final MembershipRepository membershipRepository;
    private final DebtRepository debtRepository;
    private final MembershipService membershipService;
    private final TransactionRepository transactionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public GroupTransactionService(
            GroupRepository groupRepository,
            MembershipRepository membershipRepository,
            DebtRepository debtRepository,
            MembershipService membershipService,
            TransactionRepository transactionRepository,
            SimpMessagingTemplate messagingTemplate) {
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.debtRepository = debtRepository;
        this.membershipService = membershipService;
        this.transactionRepository = transactionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public void addGroupTransaction(GroupTransactionDTO dto, User currentUser) {
        Group group = groupRepository.findById(dto.getGroupId())
                .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono grupy"));

        List<Membership> members = membershipRepository.findByGroupId(group.getId());
        List<Membership> selectedMembers;

        List<Long> selectedUserIds = dto.getSelectedUserIds();

        if (selectedUserIds == null || selectedUserIds.isEmpty()) {
            selectedMembers = members; // Domyślnie cała grupa
        } else {
            selectedMembers = selectParticipants(dto, members, currentUser);
        }

        if (selectedMembers.isEmpty()) {
            throw new IllegalStateException("Grupa nie ma członków, nie mozna dodac transakcji.");
        }

        Transaction personalTransaction = new Transaction();
        personalTransaction.setAmount(dto.getAmount());
        personalTransaction.setType(pk.ni.pasir_kurzawski_kacper.model.TransactionType.valueOf(dto.getType()));
        personalTransaction.setNotes("Wydatek grupowy: " + dto.getTitle());
        personalTransaction.setUser(currentUser);
        personalTransaction.setTimestamp(java.time.LocalDateTime.now());
        transactionRepository.save(personalTransaction);

        String message = String.format("Użytkownik %s dodał nowy wydatek grupowy: %s na kwotę %.2f",
                currentUser.getEmail(), dto.getTitle(), dto.getAmount());
        messagingTemplate.convertAndSend("/topic/group/" + group.getId(), message);

        double amountPerUser = dto.getAmount() / selectedMembers.size();
        boolean expense = "EXPENSE".equals(dto.getType());

        for (Membership member : selectedMembers) {
            User otherUser = member.getUser();
            if (!otherUser.getId().equals(currentUser.getId())) {
                Debt debt = new Debt();
                debt.setDebtor(expense ? otherUser : currentUser);
                debt.setCreditor(expense ? currentUser : otherUser);
                debt.setGroup(group);
                debt.setAmount(amountPerUser);
                debt.setTitle(dto.getTitle());
                debtRepository.save(debt);
            }
        }
    }

    private List<Membership> selectParticipants(
            GroupTransactionDTO transactionDTO,
            List<Membership> members,
            User currentUser) {

        List<Long> selectedUserIds = transactionDTO.getSelectedUserIds();
        if (selectedUserIds == null || selectedUserIds.isEmpty()) {
            return members;
        }

        java.util.Set<Long> uniqueSelectedUserIds = selectedUserIds.stream().collect(java.util.stream.Collectors.toSet());
        List<Membership> selectedMembers = members.stream()
                .filter(membership -> uniqueSelectedUserIds.contains(membership.getUser().getId()))
                .toList();

        if (selectedMembers.size() != uniqueSelectedUserIds.size()) {
            throw new IllegalStateException("Wszyscy wybrani uzytkownicy musza byc członkami grupy.");
        }

        boolean currentUserSelected = selectedMembers.stream()
                .anyMatch(membership -> membership.getUser().getId().equals(currentUser.getId()));

        if (!currentUserSelected) {
            throw new IllegalStateException("Aktualny uzytkownik musi byc uczestnikiem transakcji grupowej.");
        }

        if (selectedMembers.size() < 2) {
            throw new IllegalStateException("Transakcja grupowa wymaga co najmniej dwoch uczestnikow.");
        }

        return selectedMembers;
    }
}
