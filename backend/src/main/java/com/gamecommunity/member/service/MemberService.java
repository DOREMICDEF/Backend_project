package com.gamecommunity.member.service;

import com.gamecommunity.common.util.EmailAddress;
import com.gamecommunity.member.dto.*;
import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.member.repository.UserRepository;
import com.gamecommunity.security.JwtTokenProvider;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtTokenProvider tokens;
    private final String dummyHash;

    public MemberService(UserRepository users, PasswordEncoder passwords, JwtTokenProvider tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
        this.dummyHash = passwords.encode("unused account lookup");
    }

    @Transactional
    public MemberResponse register(RegisterRequest input) {
        String email = EmailAddress.normalize(input.email());
        String nickname = input.nickname().strip();
        checkPasswordLength(input.password());
        if (nickname.length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "닉네임은 2자 이상 입력해 주세요.");
        }
        if (users.existsByEmail(email) || users.existsByNickname(nickname)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 이메일 또는 닉네임입니다.");
        }
        AppUser member = new AppUser(email, nickname, passwords.encode(input.password()), "USER");
        return MemberResponse.from(users.saveAndFlush(member));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest input) {
        checkPasswordLength(input.password());
        AppUser user = users.findByEmail(EmailAddress.normalize(input.email())).orElse(null);
        boolean matches = passwords.matches(input.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호를 확인해 주세요.");
        }
        return new LoginResponse(tokens.issue(user), MemberResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AppUser currentUser(Principal principal) {
        if (principal != null) {
            return users.findByEmail(principal.getName()).orElseThrow(MemberService::loginRequired);
        }
        throw loginRequired();
    }

    private static ResponseStatusException loginRequired() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요.");
    }

    private static void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }
    }
}
