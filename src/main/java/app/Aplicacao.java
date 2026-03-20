package app;

import static spark.Spark.*;
import service.UsuarioService;

public class Aplicacao {

    private static UsuarioService usuarioService = new UsuarioService();

    public static void main(String[] args) {
        // Determina a subida do servidor Spark apontando para 6789.
        port(6789);

        // Torna explícito que as páginas estáticas simples (como index.html) repousam nessa pasta (via classpath)
        staticFiles.location("/public");

        // CREATE (Aciona Rota POST da Tag Form)
        post("/usuario/insert", (request, response) -> usuarioService.insert(request, response));

        // READ (Listagem principal da aplicação)
        get("/usuario/list", (request, response) -> usuarioService.getAll(request, response));

        // SHOW UPDATE (Aciona view para alteração via click na âncora da Tabela)
        get("/usuario/update/:id", (request, response) -> usuarioService.getToUpdate(request, response));

        // UPDATE VIA POST (Envia as informações pelo segundo formulário do projeto)
        post("/usuario/update/:id", (request, response) -> usuarioService.update(request, response));

        // DELETE VIA GET (Simplesmente clicando no botão deletar injeta ação e reflete recarga rápida pro menu)
        get("/usuario/delete/:id", (request, response) -> usuarioService.delete(request, response));
    }
}
