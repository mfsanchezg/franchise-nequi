package co.com.nequi.franchises.model.franchise;
import lombok.*;
//import lombok.NoArgsConstructor;


@Value
@Builder(toBuilder = true)
public class Franchise {
    String id;
    String name;
}
