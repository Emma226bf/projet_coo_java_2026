// ibrahim
package presentation;
import donnees.TicketDAO;
import metier.*;
public class TestTicketDAO {
    public static void main(String[] args) throws Exception {
        TicketDAO dao = new TicketDAO();
        if (dao.estDejaGare("22BB4455")) {
            System.out.println("Ce vehicule est deja gare");
        } else {
            Place place = dao.listerPlacesLibres(TypeVehicule.VOITURE).get(0);
            int numero = dao.enregistrerEntree(new Voiture("22BB4455", null), place, new Agent("agent1", "1234"));
            System.out.println("Ticket n° " + numero + ", place " + place.getNumero());
        }
    }
}