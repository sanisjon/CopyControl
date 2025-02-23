package cz.cvut.printer_rental.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RepairItemRequest {
  private Integer sparePartId;
  private int amount;
  private double price;
}
