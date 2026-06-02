package pk.ni.pasir_kurzawski_kacper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pk.ni.pasir_kurzawski_kacper.model.Group;
import pk.ni.pasir_kurzawski_kacper.model.User;

import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findByMemberships_User(User user);
}
