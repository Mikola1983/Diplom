package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/ads/{adId}/comments")
@RequiredArgsConstructor
@Tag(name = "Комментарии")
public class CommentController {

    private final CommentService commentService;

    /**
     * Получает список комментариев для конкретного объявления.
     * <p>
     * Возвращает объект {@link Comments}, содержащий общее количество комментариев
     * и список объектов {@link Comment}.
     * </p>
     *
     * @param adId идентификатор объявления, к которому относятся комментарии
     * @return ResponseEntity с объектом {@link Comments} (200 OK)
     */
    @Operation(operationId = "getComments", summary = "Получение комментариев объявления", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Comments.class)))
    @GetMapping
    public ResponseEntity<Comments> getCommentsByAdId(@PathVariable int adId) {
        Comments comments = commentService.getCommentsByAdId(adId);
        return ResponseEntity.ok(comments);
    }

    /**
     * Добавляет новый комментарий к указанному объявлению.
     * <p>
     * Требует авторизации. Создает комментарий от имени текущего пользователя.
     * Текст комментария передается в теле запроса в формате DTO {@link CreateOrUpdateComment}.
     * </p>
     *
     * @param adId       идентификатор объявления
     * @param commentDto объект {@link CreateOrUpdateComment} с текстом комментария
     * @return ResponseEntity с созданным объектом {@link Comment} (200 OK)
     * @throws IllegalStateException если пользователь не авторизован
     */
    @Operation(operationId = "addComment", summary = "Добавление комментария к объявлению", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Comment.class)))
    @PostMapping
    public ResponseEntity<Comment> addComment(@PathVariable int adId, @RequestBody CreateOrUpdateComment commentDto) {
        Comment newComment = commentService.addComment(adId, commentDto);
        return ResponseEntity.ok(newComment);
    }

    /**
     * Удаляет комментарий по его идентификатору.
     * <p>
     * Доступ к удалению имеют только автор комментария или пользователь с ролью ADMIN.
     * При попытке удаления чужого комментария выбрасывается исключение доступа.
     * </p>
     *
     * @param adId      идентификатор объявления (используется для контекста безопасности)
     * @param commentId идентификатор удаляемого комментария
     * @return пустой ResponseEntity со статусом 204 No Content при успешном удалении
     */
    @Operation(operationId = "deleteComment", summary = "Удаление комментария", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK")
    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable int adId, @PathVariable int commentId) {
        commentService.deleteComment(adId, commentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Обновляет текст существующего комментария.
     * <p>
     * Аналогично удалению, доступ к обновлению имеют только автор комментария или ADMIN.
     * Новый текст передается в теле запроса.
     * </p>
     *
     * @param adId       идентификатор объявления
     * @param commentId  идентификатор обновляемого комментария
     * @param commentDto объект {@link CreateOrUpdateComment} с новым текстом
     * @return ResponseEntity с обновленным объектом {@link Comment} (200 OK)
     */
    @Operation(operationId = "updateComment", summary = "Обновление комментария", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Comment.class)))
    @PutMapping("/{commentId}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable int adId,
            @PathVariable int commentId,
            @RequestBody CreateOrUpdateComment commentDto) {

        Comment updatedComment = commentService.updateComment(adId, commentId, commentDto);
        return ResponseEntity.ok(updatedComment);
    }
}
