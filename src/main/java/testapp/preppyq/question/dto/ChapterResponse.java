package testapp.preppyq.question.dto;

public record ChapterResponse(
        Long id,
        Long subjectId,
        String name,
        Integer displayOrder,
        Long questionCount,
        String yearRange
) {
}
