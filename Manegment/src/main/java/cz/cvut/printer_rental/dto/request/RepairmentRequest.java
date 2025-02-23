package cz.cvut.printer_rental.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RepairmentRequest {
  private Integer printerId;
  private String description;
  private int workPrice;
  private List<RepairItemRequest> repairItems;
}
