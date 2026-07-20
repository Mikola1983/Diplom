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

    /**
     * Получает список комментариев для конкретного объявления.
     * Формирует объект Comments, содержащий общее количество и список результатов.
     *
     * @param adId идентификатор объявления.
     * @return объект Comments с данными комментариев.
     */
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

    /**
     * Добавляет новый комментарий к объявлению.
     * Требует авторизации. Комментарий может оставить только авторизованный пользователь.
     *
     * @param adId       идентификатор объявления, к которому добавляется комментарий.
     * @param commentDto данные комментария (текст).
     * @return созданный объект Comment.
     * @throws IllegalStateException    если пользователь не авторизован.
     * @throws IllegalArgumentException если объявление не найдено.
     */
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

    /**
     * Удаляет комментарий.
     * Доступ к удалению имеют только автор комментария или администратор системы.
     *
     * @param adId      идентификатор объявления (для контекста безопасности).
     * @param commentId идентификатор удаляемого комментария.
     * @throws AccessDeniedException    если пользователь не является автором или администратором.
     * @throws IllegalArgumentException если комментарий не найден.
     */
    @Override
    public void deleteComment(int adId, int commentId) {
        CommentEntity entity = commentRepository.findById((long) commentId)
                .orElseThrow(() -> new IllegalArgumentException("Комментарий не найден"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
        String currentUserEmail = auth.getName();
        UserDetails currentUserDetails = (UserDetails) auth.getPrincipal();

        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(AppConstants.ROLE_ADMIN));

        if (!isAdmin && !entity.getAuthor().getEmail().equals(currentUserEmail)) {
            log.warn("Попытка удаления/обновления чужого комментария ID: {} пользователем: {}", commentId, currentUserEmail);
            throw new AccessDeniedException("Вы не можете удалять/обновлять чужие комментарии");
        }
        commentRepository.deleteById((long) commentId);
    }

    /**
     * Обновляет текст существующего комментария.
     * Доступ к обновлению имеют только автор комментария или администратор системы.
     *
     * @param adId       идентификатор объявления.
     * @param commentId  идентификатор обновляемого комментария.
     * @param commentDto новые данные комментария.
     * @return обновленный объект Comment.
     * @throws AccessDeniedException    если пользователь не является автором или администратором.
     * @throws IllegalArgumentException если комментарий не найден.
     */
    @Override
    public Comment updateComment(int adId, int commentId, CreateOrUpdateComment commentDto) {
        CommentEntity entity = commentRepository.findById((long) commentId)
                .orElseThrow(() -> new IllegalArgumentException("Комментарий не найден"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Требуется авторизация");
        }
        String currentUserEmail = auth.getName();
        UserDetails currentUserDetails = (UserDetails) auth.getPrincipal();

        boolean isAdmin = currentUserDetails.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(AppConstants.ROLE_ADMIN));

        if (!isAdmin && !entity.getAuthor().getEmail().equals(currentUserEmail)) {
            log.warn("Попытка удаления/обновления чужого комментария ID: {} пользователем: {}", commentId, currentUserEmail);
            throw new AccessDeniedException("Вы не можете удалять/обновлять чужие комментарии");
        }
        entity.setText(commentDto.getText());
        CommentEntity updated = commentRepository.save(entity);
        return commentMapper.toDto(updated);
    }
}