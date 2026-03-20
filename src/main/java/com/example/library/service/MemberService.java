package com.example.library.service;

import com.example.library.api.dto.CreateMemberRequest;
import com.example.library.api.dto.MemberResponse;
import com.example.library.api.dto.UpdateMemberRequest;
import com.example.library.domain.Member;
import com.example.library.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> list() {
        return memberRepository.findAll().stream().map(MemberService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return toResponse(memberRepository.findById(id).orElseThrow(() -> new NotFoundException("member not found: " + id)));
    }

    @Transactional
    public MemberResponse create(CreateMemberRequest req) {
        memberRepository.findByMemberNo(req.memberNo()).ifPresent(m -> { throw new BadRequestException("memberNo already exists: " + req.memberNo()); });
        Member m = new Member();
        m.setMemberNo(req.memberNo());
        m.setName(req.name());
        m.setPhone(req.phone());
        m.setEmail(req.email());
        return toResponse(memberRepository.save(m));
    }

    @Transactional
    public MemberResponse update(Long id, UpdateMemberRequest req) {
        Member m = memberRepository.findById(id).orElseThrow(() -> new NotFoundException("member not found: " + id));
        m.setName(req.name());
        m.setPhone(req.phone());
        m.setEmail(req.email());
        m.setStatus(req.status());
        return toResponse(memberRepository.save(m));
    }

    @Transactional
    public void delete(Long id) {
        if (!memberRepository.existsById(id)) throw new NotFoundException("member not found: " + id);
        memberRepository.deleteById(id);
    }

    static MemberResponse toResponse(Member m) {
        return new MemberResponse(
                m.getId(),
                m.getMemberNo(),
                m.getName(),
                m.getPhone(),
                m.getEmail(),
                m.getStatus(),
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }
}

