package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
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
        // Можно добавить проверку прав: удалять может только автор или админ
        commentRepository.deleteById((long) commentId);
    }

    @Override
    public Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto) {
        CommentEntity entity = commentRepository.findById((long) commentId)
                .orElseThrow(() -> new IllegalArgumentException("Комментарий не найден"));

        entity.setText(commentDto.getText());
        CommentEntity updated = commentRepository.save(entity);
        return commentMapper.toDto(updated);
    }
}