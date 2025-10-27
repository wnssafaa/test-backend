package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.NotificationSuperviseurRepository;
import com.example.Richbondbakend.repository.SuperviseurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationSuperviseurServiceTest {

    @Mock
    private NotificationSuperviseurRepository notificationSuperviseurRepository;

    @Mock
    private SuperviseurRepository superviseurRepository;

    @Mock
    private MerchendiseurRepository merchandiserRepository;

    @Mock
    private NotificationWebSocketService webSocketService;

    @InjectMocks
    private NotificationSuperviseurService notificationSuperviseurService;

    private superviseur superviseur;
    private Merchendiseur merchandiser;
    private Planification planification;

    @BeforeEach
    void setUp() {
        // Créer un superviseur de test
        superviseur = new superviseur();
        superviseur.setId(1L);
        superviseur.setUsername("superviseur1");
        superviseur.setNom("Dupont");
        superviseur.setPrenom("Jean");

        // Créer un merchandiser de test
        merchandiser = new Merchendiseur();
        merchandiser.setId(1L);
        merchandiser.setUsername("merchandiser1");
        merchandiser.setNom("Martin");
        merchandiser.setPrenom("Pierre");
        merchandiser.setSuperviseur(superviseur);

        // Créer une planification de test
        planification = new Planification();
        planification.setId(1L);
        planification.setMerchandiser(merchandiser);
        planification.setDateVisite(LocalDateTime.now().plusDays(1));
        planification.setStatut(StatutVisite.PLANIFIEE);

        // Créer un magasin de test
        Magasin magasin = new Magasin();
        magasin.setId(1L);
        magasin.setNom("Magasin Test");
        planification.setMagasin(magasin);
    }

    @Test
    void testNotifyNewPlanificationToSuperviseur() {
        // Given
        when(superviseurRepository.findById(1L)).thenReturn(Optional.of(superviseur));
        when(merchandiserRepository.findById(1L)).thenReturn(Optional.of(merchandiser));
        when(notificationSuperviseurRepository.save(any(NotificationSuperviseur.class)))
                .thenReturn(new NotificationSuperviseur());

        // When
        notificationSuperviseurService.notifyNewPlanificationToSuperviseur(planification);

        // Then
        verify(notificationSuperviseurRepository, times(1)).save(any(NotificationSuperviseur.class));
        verify(webSocketService, times(1)).sendNewPlanificationNotificationToSuperviseur(
                anyLong(), anyString(), anyString(), anyString(), anyLong());
    }

    @Test
    void testNotifyPlanificationCompletedToSuperviseur() {
        // Given
        planification.setStatut(StatutVisite.EFFECTUEE);
        when(superviseurRepository.findById(1L)).thenReturn(Optional.of(superviseur));
        when(merchandiserRepository.findById(1L)).thenReturn(Optional.of(merchandiser));
        when(notificationSuperviseurRepository.save(any(NotificationSuperviseur.class)))
                .thenReturn(new NotificationSuperviseur());

        // When
        notificationSuperviseurService.notifyPlanificationCompletedToSuperviseur(planification);

        // Then
        verify(notificationSuperviseurRepository, times(1)).save(any(NotificationSuperviseur.class));
        verify(webSocketService, times(1)).sendPlanificationCompletedNotificationToSuperviseur(
                anyLong(), anyString(), anyString(), anyString(), anyLong());
    }

    @Test
    void testNotifyOverduePlanificationToSuperviseur() {
        // Given
        when(superviseurRepository.findById(1L)).thenReturn(Optional.of(superviseur));
        when(merchandiserRepository.findById(1L)).thenReturn(Optional.of(merchandiser));
        when(notificationSuperviseurRepository.save(any(NotificationSuperviseur.class)))
                .thenReturn(new NotificationSuperviseur());

        // When
        notificationSuperviseurService.notifyOverduePlanificationToSuperviseur(planification);

        // Then
        verify(notificationSuperviseurRepository, times(1)).save(any(NotificationSuperviseur.class));
        verify(webSocketService, times(1)).sendOverduePlanificationNotificationToSuperviseur(
                anyLong(), anyString(), anyString(), anyString(), anyLong());
    }

    @Test
    void testNotifyNewPlanificationToSuperviseur_NoSuperviseur() {
        // Given
        merchandiser.setSuperviseur(null);

        // When
        notificationSuperviseurService.notifyNewPlanificationToSuperviseur(planification);

        // Then
        verify(notificationSuperviseurRepository, never()).save(any(NotificationSuperviseur.class));
        verify(webSocketService, never()).sendNewPlanificationNotificationToSuperviseur(
                anyLong(), anyString(), anyString(), anyString(), anyLong());
    }
}
