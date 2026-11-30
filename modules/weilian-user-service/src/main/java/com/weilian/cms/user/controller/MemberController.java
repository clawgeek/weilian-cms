package com.weilian.cms.user.controller;

import com.weilian.cms.common.api.Result;
import com.weilian.cms.user.entity.Member;
import com.weilian.cms.user.service.MemberService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user/member")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/bind")
    public Result<Member> bind(@RequestBody Map<String, String> body) {
        Member member = memberService.bind(
                body.get("openid"), body.get("nickname"), body.get("avatar"),
                body.get("province"), body.get("city"));
        return Result.ok(member);
    }

    @GetMapping("/{openid}")
    public Result<Member> get(@PathVariable String openid) {
        return memberService.get(openid)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(404, "会员不存在"));
    }

    @PostMapping("/{openid}/points")
    public Result<Member> addPoints(@PathVariable String openid, @RequestParam(name = "delta") int delta) {
        return Result.ok(memberService.addPoints(openid, delta));
    }
}
