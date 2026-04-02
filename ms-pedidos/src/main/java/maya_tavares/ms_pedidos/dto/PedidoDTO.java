package maya_tavares.ms_pedidos.dto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import maya_tavares.ms_pedidos.entities.ItemDoPedido;
import maya_tavares.ms_pedidos.entities.Pedido;
import maya_tavares.ms_pedidos.entities.Status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PedidoDTO {
    private Long id;

    @NotBlank(message = "Nome requerido")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    private String nome;

    @NotBlank(message = "cpf requerido")
    @Size(min = 11, max = 11, message = "O cpf deve ter 11 caracteres")
    private String cpf;

    private LocalDate data;

    @Enumerated(EnumType.STRING)
    private Status status;
    private BigDecimal valorTotal;
    private List<@Valid ItemDoPedidoDTO> itens = new ArrayList<>();

    public PedidoDTO(Pedido pedido){
        id = pedido.getId();
        nome = pedido.getNome();
        cpf = pedido.getCpf();
        data = pedido.getData();
        status = pedido.getStatus();
        valorTotal = pedido.getValorTotal();

        //para os itens do pedido
        for (ItemDoPedido item: pedido.getItens()){
            ItemDoPedido itemDTO = new ItemDoPedido(item);
            itens.add(itemDTO);
        }
    }
}
