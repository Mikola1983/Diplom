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
@RestController
@RequestMapping("/ads/{adId}/comments")
@RequiredArgsConstructor
@Tag(name = "Комментарии")
public class CommentController {

    private final CommentService commentService;

    @Operation(operationId = "getComments", summary = "Получение комментариев объявления", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Comments.class)))
    @GetMapping
    public ResponseEntity<Comments> getCommentsByAdId(@PathVariable int adId) {
        Comments comments = commentService.getCommentsByAdId(adId);
        return ResponseEntity.ok(comments);
    }

    @Operation(operationId = "addComment", summary = "Добавление комментария к объявлению", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = Comment.class)))
    @PostMapping
    public ResponseEntity<Comment> addComment(@PathVariable int adId, @RequestBody CreateOrUpdateComment commentDto) {
        Comment newComment = commentService.addComment(adId, commentDto);
        return ResponseEntity.ok(newComment);
    }

    @Operation(operationId = "deleteComment", summary = "Удаление комментария", tags = {"Комментарии"})
    @ApiResponse(responseCode = "200", description = "OK")
    // В спецификации для deleteComment стоит 200, хотя обычно 204
    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable int adId, @PathVariable int commentId) {
        commentService.deleteComment(adId, commentId);
        return ResponseEntity.noContent().build();
    }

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
