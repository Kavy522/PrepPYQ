package testapp.preppyq.question.dto;

public record SubjectResponse(
        Long id,
        String name,
        Integer displayOrder,
        Long questionCount
) {
}
