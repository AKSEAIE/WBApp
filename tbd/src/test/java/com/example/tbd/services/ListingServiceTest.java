package com.example.tbd.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.tbd.enums.Status;
import com.example.tbd.mappers.ListingMapper;
import com.example.tbd.models.PostListing;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ListingDAO;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingDAO listingDAO;
    @Mock
    private ObjectService objectService;
    @Mock
    private ListingMapper listingMapper;
    @Mock
    private ObjectImageService objectImageService;

    private ListingService listingService;

    private User owner;
    private PostListing listing;

    @BeforeEach
    void setUp() {
        listingService = new ListingService(listingDAO, objectService, listingMapper, objectImageService);

        owner = new User();
        ReflectionTestUtils.setField(owner, "userId", 1L);

        listing = new PostListing();
        listing.setListingsUser(owner);
        listing.setStatus(Status.LIVE);
    }

    @Test
    void updateStatus_rejectsNonOwner() {
        when(listingDAO.findByListingId(10L)).thenReturn(Optional.of(listing));

        assertThatThrownBy(() -> listingService.updateStatus(10L, Status.USER_INACTIVE, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");

        assertThat(listing.getStatus()).isEqualTo(Status.LIVE);
    }

    @Test
    void updateStatus_allowsOwnerToDeactivateLiveListing() {
        when(listingDAO.findByListingId(10L)).thenReturn(Optional.of(listing));

        listingService.updateStatus(10L, Status.USER_INACTIVE, 1L);

        assertThat(listing.getStatus()).isEqualTo(Status.USER_INACTIVE);
    }

    @Test
    void updateStatus_blocksChangingAnInteractionInactiveListing() {
        listing.setStatus(Status.INTERACTION_INACTIVE);
        when(listingDAO.findByListingId(10L)).thenReturn(Optional.of(listing));

        assertThatThrownBy(() -> listingService.updateStatus(10L, Status.LIVE, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("interaction inactive");
    }

    @Test
    void deleteByListingId_rejectsNonOwner() {
        when(listingDAO.findByListingId(10L)).thenReturn(Optional.of(listing));

        assertThatThrownBy(() -> listingService.deleteByListingId(10L, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not authorized");

        verify(listingDAO, never()).deleteByListingId(10L);
    }

    @Test
    void deleteByListingId_allowsOwnerToDelete() {
        when(listingDAO.findByListingId(10L)).thenReturn(Optional.of(listing));

        listingService.deleteByListingId(10L, 1L);

        verify(listingDAO).deleteByListingId(10L);
    }
}
