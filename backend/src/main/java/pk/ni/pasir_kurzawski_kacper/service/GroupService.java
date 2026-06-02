package pk.ni.pasir_kurzawski_kacper.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pk.ni.pasir_kurzawski_kacper.dto.GroupDTO;
import pk.ni.pasir_kurzawski_kacper.model.*;
import pk.ni.pasir_kurzawski_kacper.repository.GroupRepository;

import java.util.List;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final MembershipRepository membershipRepository;
    private final DebtRepository debtRepository;
    private final CurrentUserService currentUserService;

    public GroupService(
        GroupRepository groupRepository,
        MembershipRepository membershipRepository,
        DebtRepository debtRepository,
        CurrentUserService currentUserService){
    this.groupRepository = groupRepository;
    this.membershipRepository = membershipRepository;
    this.debtRepository = debtRepository;
    this.currentUserService = currentUserService;
}
    public List<Group> getAllGroups() {
        User currentUser = currentUserService.getCurrentUser();
        return groupRepository.findByMemberships_User(currentUser);
    }
    @Transactional
    public Group createGroup(GroupDTO dto) {
        User owner = currentUserService.getCurrentUser();
        Group group = new Group();
        group.setName(dto.getName());
        group.setOwner(owner);
        Group saved = groupRepository.save(group);
        Membership m = new Membership();
        m.setUser(owner);
        m.setGroup(saved);
        membershipRepository.save(m);
        return saved;
    }
    @Transactional
    public void deleteGroup(Long id) {
        Group group = groupRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Brak grupy"));
        if (!group.getOwner().getId().equals(currentUserService.getCurrentUser().getId()))
            throw new AccessDeniedException("Brak uprawnień");
        debtRepository.deleteByGroupId(id);
        membershipRepository.deleteByGroupId(id);
        groupRepository.delete(group);
    }
}