package com.sameh.crm.backend.services.cache;

import java.util.Optional;

import com.sameh.crm.backend.services.CrmUserDetails;

public interface UserCacheService {


    public Optional<CrmUserDetails> get(String id);

    public void put(CrmUserDetails userDetails);

    public void putAsync(CrmUserDetails userDetails);

    public void evict(String id);

}
