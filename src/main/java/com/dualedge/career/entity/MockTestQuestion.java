package com.dualedge.career.entity;

import com.dualedge.career.entity.embeddable.MockTestQuestionId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "mock_test_questions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_mock_test_question_number",
                        columnNames = {"mock_test_id", "question_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MockTestQuestion {

    @EmbeddedId
    @Builder.Default
    private MockTestQuestionId id = new MockTestQuestionId();

    @NotNull
    @MapsId("mockTestId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mock_test_id", nullable = false)
    private MockTest mockTest;

    @NotNull
    @MapsId("questionId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @NotNull
    @Column(name = "question_number", nullable = false)
    private Integer questionNumber;

    @Column(name = "section_name", length = 100)
    private String sectionName;
}
