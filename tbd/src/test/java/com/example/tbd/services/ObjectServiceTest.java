package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostObject;
import com.example.tbd.models.RequestObject;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ObjectDAO;

@ExtendWith(MockitoExtension.class)
class ObjectServiceTest {

    @Mock
    private ObjectDAO objectDAO;
    @Mock
    private UserService userService;
    @Mock
    private PostObjectService pObjectService;

    private ObjectService objectService;

    private User user;

    @BeforeEach
    void setUp() {
        objectService = new ObjectService(objectDAO, userService, pObjectService);

        user = new User();
        ReflectionTestUtils.setField(user, "userId", 1L);
        when(userService.findByUserId(1L)).thenReturn(user);
    }

    @Test
    void createPostObject_incrementsQuantityInsteadOfDuplicating() {
        PostObject existing = new PostObject();
        existing.setQuantity(2);
        when(objectDAO.findByObjectAndUser("Chair", 1L)).thenReturn(Optional.of(existing));
        when(pObjectService.saveObject(any(PostObject.class))).thenAnswer(inv -> inv.getArgument(0));

        PostObjectCreationRequest request = new PostObjectCreationRequest(
                "Chair", 50.0, Category.FURNITURE, 1, "desc", "Dubai", Condition.GOOD, true);

        PostObject result = objectService.createPostObject(request, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(3);
    }

    @Test
    void createPostObject_setsConditionAndMessagingAllowedOnNewItem() {
        when(objectDAO.findByObjectAndUser("Lamp", 1L)).thenReturn(Optional.empty());
        when(pObjectService.saveObject(any(PostObject.class))).thenAnswer(inv -> inv.getArgument(0));

        PostObjectCreationRequest request = new PostObjectCreationRequest(
                "Lamp", 20.0, Category.HOME_APPLIANCES, 1, "desc", "Dubai", Condition.USED, true);

        PostObject result = objectService.createPostObject(request, 1L);

        assertThat(result.getCondition()).isEqualTo(Condition.USED);
        assertThat(result.isMessagingAllowed()).isTrue();
    }

    @Test
    void createRequestObject_incrementsQuantityInsteadOfDuplicating() {
        RequestObject existing = new RequestObject();
        existing.setQuantity(1);
        when(objectDAO.findByObjectAndUser("Bike", 1L)).thenReturn(Optional.of(existing));
        when(objectDAO.save(any(Object.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestObjectCreationRequest request = new RequestObjectCreationRequest(
                "Bike", 100.0, Category.SPORTS, 1, "desc", "Dubai");

        Object result = objectService.createRequestObject(request, 1L);

        assertThat(result.getQuantity()).isEqualTo(2);
    }
}
