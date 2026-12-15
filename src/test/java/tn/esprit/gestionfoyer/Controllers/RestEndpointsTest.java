package tn.esprit.gestionfoyer.Controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.service.IBlocService;
import tn.esprit.gestionfoyer.service.IChambreService;
import tn.esprit.gestionfoyer.service.IEtudiantService;
import tn.esprit.gestionfoyer.service.IFoyerService;
import tn.esprit.gestionfoyer.service.IReservationService;
import tn.esprit.gestionfoyer.service.IUniversiteService;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.when;

@WebMvcTest(controllers = {
        BlocRestController.class,
        ChambreRestController.class,
        EtudiantRestController.class,
        FoyerRestController.class,
        ReservationRestController.class,
        UniversiteRestController.class
})
class RestEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IBlocService blocService;

    @MockitoBean
    private IChambreService chambreService;

    @MockitoBean
    private IEtudiantService etudiantService;

    @MockitoBean
    private IFoyerService foyerService;

    @MockitoBean
    private IReservationService reservationService;

    @MockitoBean
    private IUniversiteService universiteService;

    @Test
    void blocCrudEndpoints() throws Exception {
        assertEndpoint(get("/Bloc/retrieve-all-blocs"), status().isOk());
        assertEndpoint(get("/Bloc/retrieve-bloc/1"), status().isOk());
        assertEndpoint(jsonPost("/Bloc/add-bloc"), status().isCreated());
        assertEndpoint(jsonPut("/Bloc/modify-bloc"), status().isOk());
        assertEndpoint(delete("/Bloc/remove-bloc/1"), status().isNoContent());
    }

    @Test
    void chambreEndpoints() throws Exception {
        assertEndpoint(get("/Chambre/retrieve-all-chambres"), status().isOk());
        assertEndpoint(get("/Chambre/retrieve-chambre/1"), status().isOk());
        assertEndpoint(jsonPost("/Chambre/add-chambre"), status().isCreated());
        assertEndpoint(jsonPut("/Chambre/modify-chambre"), status().isOk());
        assertEndpoint(delete("/Chambre/remove-chambre/1"), status().isNoContent());
        assertEndpoint(put("/Chambre/assign-chambre-to-bloc/1/2"), status().isOk());
        assertEndpoint(get("/Chambre/get-chambres-par-nom-universite")
                .param("nomUniversite", "Université de test"), status().isOk());
        assertEndpoint(get("/Chambre/get-chambres-par-bloc-et-type/1")
                .param("typeC", "SIMPLE"), status().isOk());
        assertEndpoint(get("/Chambre/get-chambres-par-bloc-et-type-jpql/1")
                .param("typeC", "SIMPLE"), status().isOk());
    }

    @Test
    void etudiantCrudEndpoints() throws Exception {
        assertEndpoint(get("/Etudiant/retrieve-all-etudiants"), status().isOk());
        assertEndpoint(get("/Etudiant/retrieve-etudiant/1"), status().isOk());
        assertEndpoint(get("/etudiant/retrieve-etudiant/1"), status().isOk());
        assertEndpoint(post("/Etudiant/add-etudiant")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nomEt":"BenAli","prenomEt":"Sami","cin":12345678}
                        """), status().isCreated());
        assertEndpoint(post("/Etudiant/add-etudiant")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"prenomEt":"Ines","cin":87654321}
                        """), status().isBadRequest());
        assertEndpoint(jsonPut("/Etudiant/modify-etudiant"), status().isOk());
        assertEndpoint(delete("/Etudiant/remove-etudiant/1"), status().isNoContent());
    }

    @Test
    void etudiantResponseDoesNotExposePersonalFields() throws Exception {
        when(etudiantService.retrieveEtudiant(1L))
                .thenReturn(new EtudiantResponseDto(1L, "BenAli", "Sami", "ESPRIM"));

        mockMvc.perform(get("/Etudiant/retrieve-etudiant/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEtudiant").value(1))
                .andExpect(jsonPath("$.cin").doesNotExist())
                .andExpect(jsonPath("$.dateNaissance").doesNotExist());
    }

    @Test
    void foyerCrudEndpoints() throws Exception {
        assertEndpoint(get("/Foyer/retrieve-all-foyers"), status().isOk());
        assertEndpoint(get("/Foyer/retrieve-foyer/1"), status().isOk());
        assertEndpoint(jsonPost("/Foyer/add-foyer"), status().isCreated());
        assertEndpoint(jsonPost("/Foyer/ajouter-foyer-et-affecter-a-universite/1"), status().isCreated());
        assertEndpoint(jsonPut("/Foyer/modify-foyer"), status().isOk());
        assertEndpoint(delete("/Foyer/remove-foyer/1"), status().isNoContent());
    }

    @Test
    void reservationCrudEndpoints() throws Exception {
        assertEndpoint(get("/Reservation/retrieve-all-reservations"), status().isOk());
        assertEndpoint(get("/retrieve-all-reservations"), status().isOk());
        assertEndpoint(get("/reservations/etudiant/12345678"), status().isOk());
        assertEndpoint(get("/Reservation/retrieve-reservation/test-id"), status().isOk());
        assertEndpoint(jsonPost("/Reservation/add-reservation"), status().isCreated());
        assertEndpoint(post("/Reservation/ajouter-reservation/1/12345678"), status().isCreated());
        assertEndpoint(put("/Reservation/annuler-reservation/12345678"), status().isOk());
        assertEndpoint(get("/Reservation/get-reservations-par-annee-universitaire-et-nom-universite")
                .param("anneeUniversite", "2026-09-01")
                .param("nomUniversite", "Université de test"), status().isOk());
        assertEndpoint(get("/Reservation/get-chambres-non-reservees-par-nom-universite-et-type-chambre")
                .param("nomUniversite", "Université de test")
                .param("type", "SIMPLE"), status().isOk());
        assertEndpoint(jsonPut("/Reservation/modify-reservation"), status().isOk());
        assertEndpoint(delete("/Reservation/remove-reservation/test-id"), status().isNoContent());
    }

    @Test
    void reservationResponseContainsOnlySelectedRoomAndStudentData() throws Exception {
        when(reservationService.retrieveAllReservations()).thenReturn(List.of(
                new ReservationResponseDto(
                        "reservation-1",
                        null,
                        true,
                        12L,
                        TypeChambre.DOUBLE,
                        "Bloc A",
                        List.of("BenAli Sami")
                )
        ));

        mockMvc.perform(get("/retrieve-all-reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroChambre").value(12))
                .andExpect(jsonPath("$[0].typeChambre").value("DOUBLE"))
                .andExpect(jsonPath("$[0].nomBloc").value("Bloc A"))
                .andExpect(jsonPath("$[0].etudiants[0]").value("BenAli Sami"))
                .andExpect(jsonPath("$[0].etudiants[0]").isString())
                .andExpect(jsonPath("$[0].chambre").doesNotExist());
    }

    @Test
    void universiteCrudEndpoints() throws Exception {
        assertEndpoint(get("/Universite/retrieve-all-universites"), status().isOk());
        assertEndpoint(get("/Universite/retrieve-universite/1"), status().isOk());
        assertEndpoint(jsonPost("/Universite/add-universite"), status().isCreated());
        assertEndpoint(jsonPut("/Universite/modify-universite"), status().isOk());
        assertEndpoint(delete("/Universite/remove-universite/1"), status().isNoContent());
    }

    private MockHttpServletRequestBuilder jsonPost(String path) {
        return post(path).contentType(MediaType.APPLICATION_JSON).content("{}");
    }

    private MockHttpServletRequestBuilder jsonPut(String path) {
        return put(path).contentType(MediaType.APPLICATION_JSON).content("{}");
    }

    private void assertEndpoint(MockHttpServletRequestBuilder request, ResultMatcher expectedStatus)
            throws Exception {
        mockMvc.perform(request).andExpect(expectedStatus);
    }
}
