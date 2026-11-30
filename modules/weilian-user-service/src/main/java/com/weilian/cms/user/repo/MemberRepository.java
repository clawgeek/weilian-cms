package com.weilian.cms.user.repo;

import com.weilian.cms.user.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByOpenid(String openid);
}
