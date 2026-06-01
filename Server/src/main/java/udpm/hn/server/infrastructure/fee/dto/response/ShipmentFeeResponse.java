package udpm.hn.server.infrastructure.fee.dto.response;

import lombok.Data;

@Data
public class ShipmentFeeResponse {

    private Fee fee;

    @Data
    public static class Fee {
        private String name;
        private Integer fee;


    }


}