package com.crmlite.domains.auth.services;

import java.util.Optional;

public interface UserCacheService {


    public Optional<CrmUserDetails> get(String id);

    public void put(CrmUserDetails userDetails);

    public void putAsync(CrmUserDetails userDetails);

    public void evict(String id);

}
