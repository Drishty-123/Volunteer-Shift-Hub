package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.controller.VolunteerShiftController;
import edu.sst.volunteershifthub.controller.OrganizerProfileController;
import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Lab02ContractVerificationTest {

    @Test
    void verifyRequiredClassMappingsAndMethodSignatures() {
        assertThat(OrganizerProfileController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/profiles");
        assertThat(VolunteerShiftController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/listings");

        assertThat(methodNames(OrganizerProfileController.class))
                .contains("create", "findAll", "findById", "replace", "patch", "searchByTag");
        assertThat(methodNames(VolunteerShiftController.class))
                .contains("create", "findAll", "findById", "replace", "patch", "searchByTag", "findByOwnerId");

        assertThat(methodNames(OrganizerProfileService.class))
                .contains("create", "findAll", "findById", "replace", "patch", "searchByTag");
        assertThat(methodNames(VolunteerShiftService.class))
                .contains("create", "findAll", "findById", "replace", "patch", "searchByTag", "findByOwnerId");

        assertThat(JpaRepository.class.isAssignableFrom(OrganizerProfileRepository.class)).isTrue();
        assertThat(JpaRepository.class.isAssignableFrom(VolunteerShiftRepository.class)).isTrue();
        assertThat(methodNames(OrganizerProfileRepository.class))
                .contains("findByEmailIgnoreCase", "findDistinctByTag");
        assertThat(methodNames(VolunteerShiftRepository.class))
                .contains("findDistinctByTag", "findByOwner_Id");
    }

    @Test
    void verifyServiceReturnTypesAndNoEntityLeaksInControllers() {
        assertSingleReturnType(OrganizerProfileService.class, "create", OrganizerProfileResponse.class);
        assertListReturnType(OrganizerProfileService.class, "findAll", OrganizerProfileResponse.class);
        assertSingleReturnType(OrganizerProfileService.class, "findById", OrganizerProfileResponse.class);
        assertSingleReturnType(OrganizerProfileService.class, "replace", OrganizerProfileResponse.class);
        assertSingleReturnType(OrganizerProfileService.class, "patch", OrganizerProfileResponse.class);
        assertListReturnType(OrganizerProfileService.class, "searchByTag", OrganizerProfileResponse.class);

        assertSingleReturnType(VolunteerShiftService.class, "create", VolunteerShiftResponse.class);
        assertListReturnType(VolunteerShiftService.class, "findAll", VolunteerShiftResponse.class);
        assertSingleReturnType(VolunteerShiftService.class, "findById", VolunteerShiftResponse.class);
        assertSingleReturnType(VolunteerShiftService.class, "replace", VolunteerShiftResponse.class);
        assertSingleReturnType(VolunteerShiftService.class, "patch", VolunteerShiftResponse.class);
        assertListReturnType(VolunteerShiftService.class, "searchByTag", VolunteerShiftResponse.class);
        assertListReturnType(VolunteerShiftService.class, "findByOwnerId", VolunteerShiftResponse.class);

        assertNoEntityInSignature(OrganizerProfileController.class);
        assertNoEntityInSignature(VolunteerShiftController.class);

        // Verify all 8 required DTO classes exist in .dto package
        assertThat(List.of(
                OrganizerProfileCreateRequest.class, OrganizerProfileReplaceRequest.class, OrganizerProfilePatchRequest.class, OrganizerProfileResponse.class,
                VolunteerShiftCreateRequest.class, VolunteerShiftReplaceRequest.class, VolunteerShiftPatchRequest.class, VolunteerShiftResponse.class
        )).allMatch(c -> c.getPackageName().equals("edu.sst.volunteershifthub.dto"));
    }

    private Set<String> methodNames(Class<?> type) {
        return Stream.of(type.getDeclaredMethods())
                .map(Method::getName)
                .collect(Collectors.toSet());
    }

    private Method findMethod(Class<?> type, String name) {
        return Stream.of(type.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing method " + name + " on " + type.getSimpleName()));
    }

    private void assertSingleReturnType(Class<?> type, String name, Class<?> expected) {
        assertThat(findMethod(type, name).getReturnType()).isEqualTo(expected);
    }

    private void assertListReturnType(Class<?> type, String name, Class<?> elementType) {
        Method method = findMethod(type, name);
        assertThat(method.getReturnType()).isEqualTo(List.class);
        Type genericReturn = method.getGenericReturnType();
        assertThat(genericReturn).isInstanceOf(ParameterizedType.class);
        Type actualArg = ((ParameterizedType) genericReturn).getActualTypeArguments()[0];
        assertThat(actualArg).isEqualTo(elementType);
    }

    private void assertNoEntityInSignature(Class<?> controllerClass) {
        for (Method m : controllerClass.getDeclaredMethods()) {
            assertThat(m.getReturnType().getName()).doesNotContain(".entity.");
            assertThat(m.getGenericReturnType().getTypeName()).doesNotContain(".entity.");
            for (Class<?> param : m.getParameterTypes()) {
                assertThat(param.getName()).doesNotContain(".entity.");
            }
        }
        assertThat(OrganizerProfile.class.getPackageName()).isEqualTo("edu.sst.volunteershifthub.entity");
        assertThat(VolunteerShift.class.getPackageName()).isEqualTo("edu.sst.volunteershifthub.entity");
    }
}
