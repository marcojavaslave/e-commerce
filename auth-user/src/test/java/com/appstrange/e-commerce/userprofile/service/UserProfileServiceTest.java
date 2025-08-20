package com.appstrange.demoapp.userprofile.service;

import com.appstrange.demoapp.auth.database.entity.Role;
import com.appstrange.demoapp.auth.database.entity.User;
import com.appstrange.demoapp.auth.database.repository.UserRepository;
import com.appstrange.demoapp.common.exception.ResourceNotFoundException;
import com.appstrange.demoapp.common.model.UserProfileViewPostDTO;
import com.appstrange.demoapp.userprofile.database.entity.UserProfile;
import com.appstrange.demoapp.userprofile.database.repository.UserProfileRepository;
import com.appstrange.demoapp.userprofile.model.UserProfileViewDTO;
import com.appstrange.demoapp.userprofile.model.UserProfileWriteDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserProfileRepository userProfileRepository;
    @InjectMocks private UserProfileService userProfileService;

    private User user;
    private UserProfile userProfile;
    private UserProfileWriteDTO writeDTO;
    private UserProfileViewDTO viewDTO;

    @BeforeEach
    void setUp() {
        var role =
                Role.builder()
                        .id(1L)
                        .name("ROLE_USER")
                        .build();
        user = User.builder()
                .id(1L)
                .email("test@mail.com")
                .username("testuser")
                .password("password")
                .enabled(true)
                .created_at(LocalDateTime.now())
                .roles(Set.of(role))
                .build();
        writeDTO = UserProfileWriteDTO.builder()
                .id(1L)
                .firstName("Pippo")
                .lastName("Franco")
                .bio("Biografia")
                .location("Milano")
                .website("http://www.fakesite.com")
                .birthdate(LocalDate.parse("1980-01-10"))
                .userId(1L)
                .build();
        viewDTO = UserProfileViewDTO.builder()
                .firstName("Pippo")
                .lastName("Franco")
                .bio("Biography")
                .location("Roma")
                .birthdate(LocalDate.of(1970, 3, 10))
                .website("https://www.pippofranco.com")
                .username("pippofranco")
                .email("p.franco@email.com")
                .roles(List.of("ROLE_USER"))
                .build();
        userProfile = UserProfile.builder()
                .id(1L)
                .firstName("Pippo")
                .lastName("Franco")
                .bio("Test bio")
                .location("Roma")
                .birthdate(LocalDate.of(1990, 1, 1))
                .website("https://example.com")
                .user(user)
                .build();
    }

    @Test
    void createUserProfileAfterRegister_shouldReturnDTO() {
        // given
        when(userProfileRepository.save(any(UserProfile.class)))
                .thenAnswer(invocation -> {
                    UserProfile saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });
        // when
        UserProfileViewDTO dto = userProfileService.createUserProfileAfterRegister(writeDTO, user);

        // then
        // controllo sull'oggetto passato alla save
        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileRepository).save(captor.capture());
        UserProfile captured = captor.getValue();
        assertEquals("Pippo", captured.getFirstName());
        assertEquals("Franco", captured.getLastName());
        assertEquals("Biografia", captured.getBio());
        assertEquals("Milano", captured.getLocation());
        assertEquals("http://www.fakesite.com", captured.getWebsite());
        assertEquals(LocalDate.parse("1980-01-10"), captured.getBirthdate());

        // controllo sul dto restituito dal metodo
        assertNotNull(dto);
        assertEquals("Pippo", dto.getFirstName());
        assertEquals("Franco", dto.getLastName());
        assertEquals("Biografia", dto.getBio());
        assertEquals("Milano", dto.getLocation());
        assertEquals("http://www.fakesite.com", dto.getWebsite());
        assertEquals(LocalDate.parse("1980-01-10"), dto.getBirthdate());
        assertTrue(dto.getRoles().contains("ROLE_USER"));
        assertEquals("testuser", dto.getUsername());

        // sostituito da captor: verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void createUserProfileAfterRegister_shouldHandleNullOptionalFields() {
        // given
        // simula il salvataggio con restituzione di un'istanza con id valorizzato
        when(
                userProfileRepository.save(
                   any(UserProfile.class)
                )
        ).thenAnswer(
                invocationOnMock -> {
                    UserProfile saved = invocationOnMock.getArgument(0);
                    saved.setId(15L);
                    return saved;
                }
        );
        // preparo un DTO con solo i campi obbligatori valorizzati
        UserProfileWriteDTO writeDTOPartial =
                UserProfileWriteDTO.builder()
                        .firstName("Anna")
                        .lastName("Bianchi")
                        .userId(0L)
                        .build();
        // bio, website, location, birthdate -> null di default

        // when
        UserProfileViewDTO returnDto = userProfileService.createUserProfileAfterRegister(writeDTOPartial, user);

        // then
        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileRepository).save(captor.capture());
        UserProfile captured = captor.getValue();
        assertEquals("", captured.getBio());
        assertEquals("", captured.getWebsite());
        assertEquals("", captured.getLocation());
        assertNull(captured.getBirthdate());
        assertEquals("Anna", captured.getFirstName());
        assertEquals("Bianchi", captured.getLastName());

        // controllo sul dto restituito dal metodo
        assertNotNull(returnDto);
        assertEquals("Anna", returnDto.getFirstName());
        assertEquals("Bianchi", returnDto.getLastName());
        assertEquals("", returnDto.getBio());
        assertEquals("", returnDto.getLocation());
        assertEquals("", returnDto.getWebsite());
        assertNull(returnDto.getBirthdate());
        assertTrue(returnDto.getRoles().contains("ROLE_USER"));
        assertEquals("testuser", returnDto.getUsername());
    }

    @Test
    void createUserProfile_shouldReturnDTO() {
        // given
        when(userRepository.findById(writeDTO.getUserId())).thenReturn(Optional.of(user));
        when(userProfileRepository.save(any(UserProfile.class)))
                .thenAnswer(invocation -> {
                    UserProfile saved = invocation.getArgument(0);
                    saved.setId(100L); // simula l'id assegnato dal DB
                    return saved;
                });

        // When
        UserProfileViewDTO dto = userProfileService.createUserProfile(writeDTO);
        // Then
        assertNotNull(dto);
        assertEquals("Pippo", dto.getFirstName());
        assertEquals("testuser", dto.getUsername());
        assertTrue(dto.getRoles().contains("ROLE_USER"));

        verify(userRepository).findById(1L);
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void getUserProfile_shouldReturnDTO() {
        // Given
        Long userProfileId = 1L;
        // mocking: simula il repository che trova il profilo
        when(
                userProfileRepository.findById(userProfileId)
        ).thenReturn(
                Optional.of(userProfile)
        );
        // When
        UserProfileViewDTO returnDTO = userProfileService.getUserProfile(userProfileId);

        // Then
        assertNotNull(returnDTO);
        assertEquals(1L, returnDTO.getId());
        assertEquals("Pippo", returnDTO.getFirstName());
        assertEquals("Franco", returnDTO.getLastName());
        assertEquals("Test bio", returnDTO.getBio());
        assertEquals("Roma", returnDTO.getLocation());
        assertEquals(LocalDate.of(1990, 1, 1), returnDTO.getBirthdate());
        assertEquals("https://example.com", returnDTO.getWebsite());
        assertEquals("testuser", returnDTO.getUsername());
        assertEquals("test@mail.com", returnDTO.getEmail());
        assertTrue(returnDTO.getRoles().contains("ROLE_USER"));
        verify(userProfileRepository).findById(userProfileId);
    }

    @Test
    void getUserProfile_shouldThrowExceptionWhenNotFound() {
        // Given
        Long nonExistentId = 999L;
        when(userProfileRepository.findById(nonExistentId))
                .thenReturn(Optional.empty());
        // When + Then
        assertThrows(
                ResourceNotFoundException.class,
                () -> userProfileService.getUserProfile(nonExistentId),
                "Expected ResourceNotFoundException when profile not found"
        );
        verify(userProfileRepository).findById(nonExistentId);
    }

    @Test
    void getUserProfileForPost_shouldReturnDTO() {
        // Given
        Long userProfileId = 1L;
        when(
                userProfileRepository.findById(userProfileId)
        ).thenReturn(
                Optional.of(userProfile)
        );
        // When
        UserProfileViewPostDTO responseDTO = userProfileService.getUserProfileForPost(userProfileId);
        // Then
        assertNotNull(responseDTO);
        assertEquals(1L, responseDTO.getId());
        assertEquals("Pippo", responseDTO.getFirstName());
        assertEquals("Franco", responseDTO.getLastName());
        assertEquals("testuser", responseDTO.getUsername());
        verify(userProfileRepository).findById(userProfileId);
    }

    @Test
    void getUserProfileForPost_shouldThrowExceptionWhenNotFound() {
        // Given
        Long nonExistentId = 999L;
        when(userProfileRepository.findById(nonExistentId))
                .thenReturn(Optional.empty());
        // When + Then
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> userProfileService.getUserProfileForPost(nonExistentId),
                "Expected ResourceNotFoundException when profile not found"
        );
        assertEquals("Resource UserProfile not found with id = 999.", ex.getMessage());
        verify(userProfileRepository).findById(nonExistentId);
    }

    @Test
    void updateUserProfile_shouldUpdateAndReturnDTO() {
        // Given
        when(userProfileRepository.findById(writeDTO.getId())).thenReturn(
                Optional.of(userProfile)
        );
        when(userProfileRepository.save(userProfile)).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0)
        );
        // When
        UserProfileViewDTO result = userProfileService.updateUserProfile(writeDTO);
        // Then
        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileRepository).save(userProfileCaptor.capture());
        UserProfile saved = userProfileCaptor.getValue();

        // verifica DTO resituito
        assertNotNull(result);
        assertEquals(writeDTO.getFirstName(), result.getFirstName());
        assertEquals(writeDTO.getLastName(), result.getLastName());
        assertEquals(writeDTO.getBio(), result.getBio());
        assertEquals(writeDTO.getLocation(), result.getLocation());
        assertEquals(writeDTO.getBirthdate(), result.getBirthdate());
        assertEquals(writeDTO.getWebsite(), result.getWebsite());

        // verifica oggetto salvato
        assertNotNull(saved);
        assertEquals(writeDTO.getFirstName(), saved.getFirstName());
        assertEquals(writeDTO.getLastName(), saved.getLastName());
        assertEquals(writeDTO.getBio(), saved.getBio());
        assertEquals(writeDTO.getLocation(), saved.getLocation());
        assertEquals(writeDTO.getBirthdate(), saved.getBirthdate());
        assertEquals(writeDTO.getWebsite(), saved.getWebsite());

        // verifica che chiamo il metodo findById
        verify(userProfileRepository).findById(writeDTO.getId());
    }

    @Test
    void updateUserProfile_shouldThrowWhenUserProfileNotFound() {
        // Given
        when(userProfileRepository.findById(writeDTO.getId())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> userProfileService.updateUserProfile(writeDTO)
        );
        // messaggio custom se gestito da RepositoryUtils
        assertEquals("Resource UserProfile not found with id = 1.", ex.getMessage());
        verify(userProfileRepository).findById(writeDTO.getId());
        verify(userProfileRepository, never()).save(any());
    }

    @Test
    void updateUserProfile_shouldNotOverrideWithNullFields() {
        // Given: writeDTO con solo alcuni campi valorizzati
        writeDTO.setFirstName(null); // non deve essere sovrascritto
        writeDTO.setBio("Nuova Bio");

        when(userProfileRepository.findById(writeDTO.getId()))
                .thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).
                thenAnswer(
                        invocation -> invocation.getArgument(0)
                );

        // When
        UserProfileViewDTO result = userProfileService.updateUserProfile(writeDTO);

        // Then
        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileRepository).save(userProfileCaptor.capture());
        UserProfile userProfileSaved = userProfileCaptor.getValue();

        // verifica l'oggetto salvato
        assertEquals("Pippo", userProfileSaved.getFirstName()); // valore originale dell'entità
        assertEquals("Nuova Bio", userProfileSaved.getBio()); // nuovo valore bio

        // verifica il DTO di restituzione
        assertEquals("Pippo", result.getFirstName()); // rimasto invariato
        assertEquals("Nuova Bio", result.getBio());   // aggiornato
    }

    @Test
    void updateUserProfile_shouldNotChangeAnythingIfAllFieldsNull() {
        // Given: DTO solo con id
        UserProfileWriteDTO minimalDTO = UserProfileWriteDTO.builder().id(1L).build();

        when(userProfileRepository.findById(1L)).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        UserProfileViewDTO result = userProfileService.updateUserProfile(minimalDTO);

        // Then: confrontiamo i dati con l’originale
        ArgumentCaptor<UserProfile> userProfileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileRepository).save(userProfileCaptor.capture());
        UserProfile userProfileSaved = userProfileCaptor.getValue();

        // verifica sull'oggetto salvato
/*        assertEquals(userProfile.getFirstName(), userProfileSaved.getFirstName());
        assertEquals(userProfile.getLastName(), userProfileSaved.getLastName());
        assertEquals(userProfile.getBio(), userProfileSaved.getBio());
        assertEquals(userProfile.getLocation(), userProfileSaved.getLocation());
        assertEquals(userProfile.getWebsite(), userProfileSaved.getWebsite());
        assertEquals(userProfile.getBirthdate(), userProfileSaved.getBirthdate());
        assertEquals(userProfile.getUser(), userProfileSaved.getUser());*/

        assertThat(userProfileSaved).usingRecursiveComparison()
                .ignoringFields("id", "createdAt")
                .isEqualTo(userProfile);

        // verifica sul DTO di ritorno
        assertEquals(userProfile.getFirstName(), result.getFirstName());
        assertEquals(userProfile.getLastName(), result.getLastName());
        assertEquals(userProfile.getBio(), result.getBio());
    }

    @Test
    void updateUserProfile_shouldCallSaveExactlyOnce() {
        when(userProfileRepository.findById(writeDTO.getId())).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        userProfileService.updateUserProfile(writeDTO);

        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }
}