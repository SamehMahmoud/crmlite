package com.sameh.crm.backend.domains.organization.utilz;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.sameh.crm.backend.common.TokenGenerator;
import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

@Component
public class InvitationTokenizer {

    private TokenGenerator tokenGenerator;

    public InvitationTokenizer(@Qualifier("invitation_token_generator") TokenGenerator generator) {
        this.tokenGenerator = generator;
    }


    public String tokenize(MembershipInvitation invitation){
        Map<String,String> map = invitationToMap(invitation);
        return this.tokenGenerator.generateToken(map);
    }

    public boolean verifiy(MembershipInvitation invitation, String token){
        Map<String,String> map = invitationToMap(invitation);
        return this.tokenGenerator.verifyToken(map, token);
    }

    protected Map<String,String> invitationToMap(MembershipInvitation invitation){
        Map<String,String> sortedMap = new TreeMap<>();
        sortedMap.put("id", invitation.getId());
        sortedMap.put("organizationId", invitation.getOrgId());
        sortedMap.put("createdBy", invitation.getCreatedBy());
        sortedMap.put("email", invitation.getInviteeEmail());
        sortedMap.put("createdAt", invitation.getCreatedAt().toString());
        sortedMap.put("role", invitation.getIntendedRole().name());
        return sortedMap;
    }

}
