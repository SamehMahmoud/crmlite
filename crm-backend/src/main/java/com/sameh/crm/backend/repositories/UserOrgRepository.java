package com.sameh.crm.backend.repositories;

import com.sameh.crm.backend.entities.UserOrg;
import com.sameh.crm.backend.entities.UserOrgCompositeId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserOrgRepository extends JpaRepository<UserOrg, UserOrgCompositeId> {

    List<UserOrg> findAllByUser_Id(String userId);
}
