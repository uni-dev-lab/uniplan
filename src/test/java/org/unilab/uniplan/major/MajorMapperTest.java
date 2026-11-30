package org.unilab.uniplan.major;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.unilab.uniplan.course.Course;
import org.unilab.uniplan.course.CourseMapperImpl;
import org.unilab.uniplan.course.dto.CourseResponseDto;
import org.unilab.uniplan.faculty.Faculty;
import org.unilab.uniplan.major.dto.MajorCoursesResponseDto;
import org.unilab.uniplan.major.dto.MajorRequestDto;
import org.unilab.uniplan.major.dto.MajorResponseDto;

class MajorMapperTest {

    private static final MajorMapper mapper = new MajorMapperImpl(new CourseMapperImpl());
    private static final String MAJOR_NAME = "STD";
    private static final String OTHER_MAJOR_NAME = "SE";
    private static final String COURSE_TYPE = "Regular";
    private static final String OTHER_COURSE_TYPE = "Part time";
    private static final String COURSE_SUBTYPE = "On site";
    private static final byte COURSE_YEAR = 3;
    private static final byte OTHER_COURSE_YEAR = 1;

    @Test
    void toEntity_shouldMapAllFieldsAndIgnoreId_whenRequestDtoIsValid() {
        final UUID facultyId = UUID.randomUUID();
        final MajorRequestDto request = createRequest(facultyId, MAJOR_NAME);

        final Major entity = mapper.toEntity(request);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getFaculty()).isNotNull();
        assertSoftly(softly -> {
            softly.assertThat(entity.getFaculty().getId()).isEqualTo(facultyId);
            softly.assertThat(entity.getMajorName()).isEqualTo(MAJOR_NAME);
        });
    }

    @Test
    void toResponseDto_shouldMapAllFields_whenMajorIsValid() {
        final UUID facultyId = UUID.randomUUID();
        final Major entity = createMajor(facultyId, MAJOR_NAME, List.of());

        final MajorResponseDto majorResponseDto = mapper.toResponseDto(entity);

        assertSoftly(softly -> {
            softly.assertThat(majorResponseDto.facultyId()).isEqualTo(facultyId);
            softly.assertThat(majorResponseDto.id()).isEqualTo(entity.getId());
            softly.assertThat(majorResponseDto.majorName()).isEqualTo(entity.getMajorName());
        });
    }

    @Test
    void toFullResponseDto_shouldMapAllFields_whenMajorIsValid() {
        final UUID facultyId = UUID.randomUUID();
        final Course course = createCourse(COURSE_TYPE, COURSE_YEAR);
        final Major entity = createMajor(facultyId, MAJOR_NAME, List.of(course));

        final MajorCoursesResponseDto majorCoursesResponseDto = mapper.toFullResponseDto(entity);

        assertSoftly(softly -> {
            softly.assertThat(majorCoursesResponseDto.facultyId()).isEqualTo(facultyId);
            softly.assertThat(majorCoursesResponseDto.id()).isEqualTo(entity.getId());
            softly.assertThat(majorCoursesResponseDto.majorName())
                  .isEqualTo(entity.getMajorName());
        });
        assertThat(majorCoursesResponseDto.courses())
            .extracting(CourseResponseDto::id,
                        CourseResponseDto::courseYear,
                        CourseResponseDto::courseType,
                        CourseResponseDto::courseSubtype)
            .containsExactly(tuple(course.getId(), COURSE_YEAR, COURSE_TYPE, COURSE_SUBTYPE));
    }

    @Test
    void toResponseDtoList_shouldMapAllElements_whenListIsNotEmpty() {
        final UUID facultyId = UUID.randomUUID();
        final UUID secondFacultyId = UUID.randomUUID();
        final Major entity = createMajor(facultyId, MAJOR_NAME, List.of());
        final Major secondEntity = createMajor(secondFacultyId, OTHER_MAJOR_NAME, List.of());

        final List<MajorResponseDto> majorResponseDtoList =
            mapper.toResponseDtoList(List.of(entity, secondEntity));

        assertThat(majorResponseDtoList)
            .extracting(MajorResponseDto::majorName)
            .containsExactly(MAJOR_NAME, OTHER_MAJOR_NAME);

        assertThat(majorResponseDtoList)
            .extracting(MajorResponseDto::facultyId)
            .containsExactly(facultyId, secondFacultyId);

        assertThat(majorResponseDtoList)
            .extracting(MajorResponseDto::id)
            .containsExactly(entity.getId(), secondEntity.getId());
    }

    @Test
    void toFullResponseDtoList_shouldMapAllElements_whenListIsNotEmpty() {
        final UUID facultyId = UUID.randomUUID();
        final UUID secondFacultyId = UUID.randomUUID();
        final Course course = createCourse(COURSE_TYPE, COURSE_YEAR);
        final Course secondCourse = createCourse(OTHER_COURSE_TYPE, OTHER_COURSE_YEAR);
        final Major entity = createMajor(facultyId, MAJOR_NAME, List.of(course));
        final Major secondEntity =
            createMajor(secondFacultyId, OTHER_MAJOR_NAME, List.of(secondCourse));

        final List<MajorCoursesResponseDto> majorCoursesResponseDtoList =
            mapper.toFullResponseDtoList(List.of(entity, secondEntity));

        assertThat(majorCoursesResponseDtoList)
            .extracting(MajorCoursesResponseDto::majorName)
            .containsExactly(MAJOR_NAME, OTHER_MAJOR_NAME);

        assertThat(majorCoursesResponseDtoList)
            .extracting(MajorCoursesResponseDto::facultyId)
            .containsExactly(facultyId, secondFacultyId);

        assertThat(majorCoursesResponseDtoList)
            .extracting(MajorCoursesResponseDto::id)
            .containsExactly(entity.getId(), secondEntity.getId());

        assertThat(majorCoursesResponseDtoList.get(0).courses())
            .extracting(CourseResponseDto::id)
            .containsExactly(course.getId());

        assertThat(majorCoursesResponseDtoList.get(1).courses())
            .extracting(CourseResponseDto::id)
            .containsExactly(secondCourse.getId());
    }

    @Test
    void toResponseDtoList_shouldReturnEmptyList_whenListIsEmpty() {
        final List<MajorResponseDto> majorResponseDtoList = mapper.toResponseDtoList(List.of());

        assertThat(majorResponseDtoList).isEmpty();
    }

    @Test
    void toFullResponseDtoList_shouldReturnEmptyList_whenListIsEmpty() {
        final List<MajorCoursesResponseDto> majorCoursesResponseDtoList =
            mapper.toFullResponseDtoList(List.of());

        assertThat(majorCoursesResponseDtoList).isEmpty();
    }

    @Test
    void updateEntityFromDto_shouldUpdateAllFields_whenRequestDtoIsValid() {
        final UUID facultyId = UUID.randomUUID();
        final UUID secondFacultyId = UUID.randomUUID();
        final MajorRequestDto request = createRequest(secondFacultyId, OTHER_MAJOR_NAME);
        final Major entity = createMajor(facultyId, MAJOR_NAME, List.of());
        final Faculty original = entity.getFaculty();

        mapper.updateEntityFromDto(request, entity);

        assertThat(original.getId()).isEqualTo(facultyId);
        assertThat(entity.getFaculty()).isNotNull();
        assertSoftly(softly -> {
            softly.assertThat(entity.getFaculty().getId()).isEqualTo(request.facultyId());
            softly.assertThat(entity.getMajorName()).isEqualTo(request.majorName());
        });
        assertThat(entity.getFaculty()).isNotSameAs(original);
    }

    @Test
    void toFaculty_shouldMapId_whenFacultyIdIsGiven() {
        final UUID facultyId = UUID.randomUUID();

        final Faculty result = mapper.toFaculty(facultyId);

        assertThat(result.getId()).isEqualTo(facultyId);
    }

    private Faculty createFaculty(final UUID id) {
        final Faculty faculty = new Faculty();
        faculty.setId(id);
        return faculty;
    }

    private Course createCourse(final String courseType, final byte courseYear) {
        final Course course = new Course();
        course.setId(UUID.randomUUID());
        course.setCourseType(courseType);
        course.setCourseSubtype(COURSE_SUBTYPE);
        course.setCourseYear(courseYear);
        return course;
    }

    private Major createMajor(final UUID facultyId,
                              final String majorName,
                              final List<Course> courses) {
        final Major major = new Major(createFaculty(facultyId), majorName, courses);
        major.setId(UUID.randomUUID());
        return major;
    }

    private MajorRequestDto createRequest(final UUID facultyId, final String majorName) {
        return new MajorRequestDto(facultyId, majorName);
    }
}
