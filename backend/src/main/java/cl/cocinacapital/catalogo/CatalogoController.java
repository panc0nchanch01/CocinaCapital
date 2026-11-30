package cl.cocinacapital.catalogo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/locales")
public class CatalogoController {
    record Local(int id, @NotBlank @Size(max=160) String nombre, @NotBlank @Size(max=120) String especialidad,
        @NotBlank @Size(max=300) String direccion, @PositiveOrZero double distanciaKm,
        @Positive int valorConsumo, @Positive int valorConTicket, @Min(0) @Max(5) double calificacion,
        @PositiveOrZero int resenas, @NotNull @Size(max=2000) String imagenUrl, @NotNull @Size(max=40) String ranking,
        @NotNull @Size(max=150) String horarioLimite, @NotNull @Size(max=500) String beneficioExtra,
        @NotNull @Size(max=150) String horaValidaCanje, @Min(-90) @Max(90) double lat, @Min(-180) @Max(180) double lon) {}

    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final String clave;

    CatalogoController(JdbcTemplate db, ObjectMapper json, @Value("${CATALOGO_CLAVE:}") String clave) {
        this.db = db;
        this.json = json;
        this.clave = clave;
    }

    @GetMapping
    public List<ObjectNode> listar() {
        return db.query("SELECT id, ficha FROM locales ORDER BY id", (rs, i) -> {
            try {
                return ((ObjectNode) json.readTree(rs.getString("ficha"))).put("id", rs.getInt("id"));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Ficha ilegible", e);
            }
        });
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void crear(@RequestHeader(value="Authorization", defaultValue="") String auth, @Valid @RequestBody Local local) throws Exception {
        autorizar(auth);
        db.update("INSERT INTO locales(ficha) VALUES (?)", json.writeValueAsString(local));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizar(@RequestHeader(value="Authorization", defaultValue="") String auth, @PathVariable int id, @Valid @RequestBody Local local) throws Exception {
        autorizar(auth);
        verificarExiste(db.update("UPDATE locales SET ficha=? WHERE id=?", json.writeValueAsString(local), id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@RequestHeader(value="Authorization", defaultValue="") String auth, @PathVariable int id) {
        autorizar(auth);
        verificarExiste(db.update("DELETE FROM locales WHERE id=?", id));
    }

    private void verificarExiste(int filas) {
        if (filas == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private void autorizar(String auth) {
        if (clave.isBlank() || !MessageDigest.isEqual(("Bearer " + clave).getBytes(StandardCharsets.UTF_8), auth.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
