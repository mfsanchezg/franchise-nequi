package co.com.nequi.franchises.model.franchise;
import lombok.Value;
import lombok.Builder;


@Value
@Builder(toBuilder = true)
public class Franchise {
    String id;
    String name;
}
