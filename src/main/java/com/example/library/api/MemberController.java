package com.example.library.api;

import com.example.library.api.dto.CreateMemberRequest;
import com.example.library.api.dto.MemberResponse;
import com.example.library.api.dto.UpdateMemberRequest;
import com.example.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberResponse> list() {
        return memberService.list();
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return memberService.get(id);
    }

    @PostMapping
    public MemberResponse create(@Valid @RequestBody CreateMemberRequest req) {
        return memberService.create(req);
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequest req) {
        return memberService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}

