package com.weilian.cms.user.service;

import com.weilian.cms.user.entity.Member;
import com.weilian.cms.user.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Member bind(String openid, String nickname, String avatar, String province, String city) {
        Member member = repository.findByOpenid(openid).orElseGet(Member::new);
        member.setOpenid(openid);
        if (nickname != null) {
            member.setNickname(nickname);
        }
        if (avatar != null) {
            member.setAvatar(avatar);
        }
        member.setProvince(province);
        member.setCity(city);
        return repository.save(member);
    }

    public Optional<Member> get(String openid) {
        return repository.findByOpenid(openid);
    }

    @Transactional
    public Member addPoints(String openid, int delta) {
        Member member = repository.findByOpenid(openid)
                .orElseThrow(() -> new IllegalArgumentException("会员不存在: " + openid));
        member.setPoints(member.getPoints() + delta);
        return repository.save(member);
    }
}
