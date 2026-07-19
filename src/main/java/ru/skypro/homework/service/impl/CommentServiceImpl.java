package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import ru.skypro.homework.constants.AppConstants;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CommentService;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    @Override
    public Comments getCommentsByAdId(int adId) {
        List<CommentEntity> entities = commentRepository.findByAdPk((long) adId);

        Comments commentsDto = new Comments();
        commentsDto.setCount((int) entities.size());
        commentsDto.setResults(entities.stream()
                .map(commentMapper::toDto)
                .toList());
        return commentsDto;
    }

    @Override
    public Comment addComment(int adId, CreateOrUpdateComment commentDto) {
        AdEntity adEntity = adRepository.findById((long) adId)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация для добавления комментария");
        }

        UserEntity author = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Автор комментария не найден"));

        CommentEntity newComment = new CommentEntity();
        newComment.setText(commentDto.getText());
        newComment.setAd(adEntity);
        newComment.setAuthor(author);
        newComment.setCreatedAt(Instant.now());

        CommentEntity saved = commentRepository.save(newComment);
        return commentMapper.toDto(saved);
    }

    @Override
    public void deleteComment(int adId, int commentId) {
        CommentEntity entity = commentRepository.findById((long) commentId)
                .orElseThrow(() -> new IllegalArgumentException("Комментарий не найден"));

        // ПРОВЕРКА БЕЗОПАСНОСТИ
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
        String currentUserEmail = auth.getName();
        UserDetails currentUserDetails = (UserDetails) auth.getPrincipal();

        // Проверка на админа
        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(AppConstants.ROLE_ADMIN));

        // Разрешаем, если это автор или это админ
        if (!isAdmin && !entity.getAuthor().getEmail().equals(currentUserEmail)) {
            log.warn("Попытка удаления/обновления чужого комментария ID: {} пользователем: {}", commentId, currentUserEmail);
            throw new AccessDeniedException("Вы не можете удалять/обновлять чужие комментарии");
        }

        commentRepository.deleteById((long) commentId);
    }

    @Override
    public Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto) {
        CommentEntity entity = commentRepository.findById((long) commentId)
                .orElseThrow(() -> new IllegalArgumentException("Комментарий не найден"));

        // ПРОВЕРКА БЕЗОПАСНОСТИ: Обновлять может только автор комментария
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
        String currentUserEmail = auth.getName();
        UserDetails currentUserDetails = (UserDetails) auth.getPrincipal();

        // Проверка на админа
        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(AppConstants.ROLE_ADMIN));

        // Разрешаем, если это автор или это админ
        if (!isAdmin && !entity.getAuthor().getEmail().equals(currentUserEmail)) {
            log.warn("Попытка удаления/обновления чужого комментария ID: {} пользователем: {}", commentId, currentUserEmail);
            throw new AccessDeniedException("Вы не можете удалять/обновлять чужие комментарии");
        }

        entity.setText(commentDto.getText());
        CommentEntity updated = commentRepository.save(entity);
        return commentMapper.toDto(updated);
    }
}