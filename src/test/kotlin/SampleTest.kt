import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class SampleTest {
    internal data class Student(val name: String?, val grade: Int)

    @Test
    fun student_shouldHaveCorrectNameAndGrade() {
        // Arrange
        val expectedName = "name"
        val expectedGrade = 14
        val student = Student(expectedName, expectedGrade)

        // Act
        val name = student.name
        val grade = student.grade

        // Assert
        assertEquals(expectedName, name)
        assertEquals(expectedGrade, grade)
    }
}

