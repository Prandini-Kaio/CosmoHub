package br.prandini.cosmomatrix;

import br.prandini.cosmomatrix.model.Apod;
import br.prandini.cosmomatrix.model.Launch;
import br.prandini.cosmomatrix.model.MarsPhoto;
import br.prandini.cosmomatrix.model.Satellite;
import br.prandini.cosmomatrix.service.CnsaService;
import br.prandini.cosmomatrix.service.NasaApodService;
import br.prandini.cosmomatrix.service.NasaRoverService;
import br.prandini.cosmomatrix.service.SpacexService;

import java.util.List;

public class TestClient {
    public static void main(String[] args) {
        System.out.println("=== Cosmomatrix - Teste de APIs REST ===\n");

        testSpaceX();
        testNasaApod();
        testNasaRover();
        testCnsa();

        System.out.println("\n=== Testes concluídos ===");
    }

    private static void testSpaceX() {
        System.out.println("--- Testando SpaceX Launches API ---");
        try {
            SpacexService service = new SpacexService();
            List<Launch> launches = service.getUpcomingLaunches();
            
            if (launches != null && !launches.isEmpty()) {
                System.out.println("Sucesso! Encontrados " + launches.size() + " lançamentos próximos:");
                for (int i = 0; i < Math.min(3, launches.size()); i++) {
                    Launch launch = launches.get(i);
                    System.out.println("  - " + launch.getName() + " (Data: " + launch.getDateUtc() + ")");
                }
            } else {
                System.out.println("Nenhum lançamento encontrado");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar lançamentos SpaceX: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void testNasaApod() {
        System.out.println("--- Testando NASA APOD API ---");
        try {
            NasaApodService service = new NasaApodService();
            Apod apod = service.getApod();
            
            if (apod != null) {
                System.out.println("  Sucesso!");
                System.out.println("  Título: " + apod.getTitle());
                System.out.println("  Data: " + apod.getDate());
                System.out.println("  URL: " + apod.getUrl());
                System.out.println("  Tipo de mídia: " + apod.getMediaType());
            } else {
                System.out.println("Nenhum dado retornado");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar APOD: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println();
    }

    private static void testNasaRover() {
        System.out.println("--- Testando NASA Mars Rover Photos API ---");
        try {
            NasaRoverService service = new NasaRoverService();
            
            Integer[] solsToTry = {100, 50, 1};
            List<MarsPhoto> photos = null;
            Integer successfulSol = null;
            
            for (Integer sol : solsToTry) {
                try {
                    photos = service.getPhotos("curiosity", sol);
                    if (photos != null && !photos.isEmpty()) {
                        successfulSol = sol;
                        break;
                    }
                } catch (Exception ex) {
                    continue;
                }
            }
            
            if (photos != null && !photos.isEmpty() && successfulSol != null) {
                System.out.println("Sucesso! Encontradas " + photos.size() + " fotos para sol " + successfulSol + ":");
                for (int i = 0; i < Math.min(3, photos.size()); i++) {
                    MarsPhoto photo = photos.get(i);
                    System.out.println("  - Foto ID: " + photo.getId() + 
                                     " | Sol: " + photo.getSol() + 
                                     " | Rover: " + (photo.getRover() != null ? photo.getRover().getName() : "N/A"));
                }
            } else {
                System.out.println("  Nenhuma foto encontrada. A API pode estar temporariamente indisponível.");
                System.out.println("  Verifique sua chave API em: https://api.nasa.gov/");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar fotos do rover: " + e.getMessage());
            if (e.getMessage() != null && (e.getMessage().contains("404") || e.getMessage().contains("HTML"))) {
                System.err.println("  A API pode estar temporariamente indisponível ou a chave API pode precisar ser validada.");
                System.err.println("  Verifique: https://api.nasa.gov/");
                System.err.println("  URL testada: https://api.nasa.gov/mars-photos/api/v1/rovers/curiosity/photos");
            }
        }
        System.out.println();
    }

    private static void testCnsa() {
        System.out.println("--- Testando CNSA/RapidAPI ---");
        try {
            CnsaService service = new CnsaService();
            List<Satellite> satellites = service.getSatellites();
            
            if (satellites != null && !satellites.isEmpty()) {
                System.out.println("Sucesso! Encontrados " + satellites.size() + " satélites:");
                for (int i = 0; i < Math.min(3, satellites.size()); i++) {
                    Satellite sat = satellites.get(i);
                    System.out.println("  - " + sat.getName() + " (Status: " + sat.getStatus() + ")");
                }
            } else {
                System.out.println("Nenhum satélite encontrado (pode ser necessário configurar chave RapidAPI)");
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar satélites CNSA: " + e.getMessage());
            System.err.println("  (Nota: Esta API requer configuração de chave RapidAPI)");
        }
        System.out.println();
    }
}

