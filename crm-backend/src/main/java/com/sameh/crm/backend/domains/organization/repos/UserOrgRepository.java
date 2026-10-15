package com.sameh.crm.backend.domains.organization.repos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.organization.entities.UserOrg;
import com.sameh.crm.backend.domains.organization.entities.UserOrgCompositeId;

@Repository
public interface UserOrgRepository extends JpaRepository<UserOrg, UserOrgCompositeId> {

    List<UserOrg> findAllByUser_Id(String userId);
}
