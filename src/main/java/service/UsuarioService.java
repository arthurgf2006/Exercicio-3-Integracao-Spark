package service;

import dao.UsuarioDAO;
import model.Usuario;
import spark.Request;
import spark.Response;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class UsuarioService {
    
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Regra Interna: Lê o HTML Base da interface na pasta de Resources
    private String lerFormulario() {
        try {
            // Lendo o arquivo diretamente do disco e convertendo bytes para uma String GIGANTE.
            return new String(Files.readAllBytes(Paths.get("src/main/resources/form.html")));
        } catch (Exception e) {
            System.err.println("Erro ao ler o formulário form.html: " + e.getMessage());
            return "Erro ao carregar o formulário form.html.";
        }
    }

    // Regra Interna: Define se o formulário web submeterá "CREATE" com os inputs vazios, 
    // ou se renderizará como um UPDATE, preenchendo as tags INPUT com 'value' injetado
    private String preencherFormulario(Usuario usuario) {
        String formBase = lerFormulario();
        String htmlNovoFormulario = "";

        if (usuario != null) {
            // Edição (já temos um usuario da query) - Notem a varíavel de action mandando pro UPDATE/:id
            htmlNovoFormulario += "<form action=\"/usuario/update/" + usuario.getId() + "\" method=\"POST\">\n" +
                           "<label>Nome:</label>\n" +
                           "<input type=\"text\" name=\"nome\" value=\"" + usuario.getNome() + "\" required>\n" +
                           "<label>Email:</label>\n" +
                           "<input type=\"email\" name=\"email\" value=\"" + usuario.getEmail() + "\" required>\n" +
                           "<label>Senha:</label>\n" +
                           "<input type=\"password\" name=\"senha\" value=\"" + usuario.getSenha() + "\" required>\n" +
                           "<button type=\"submit\" class=\"btn-update\">Atualizar</button>\n" +
                           "<a href=\"/usuario/list\">← Cancelar e Voltar</a>\n" +
                           "</form>";
        } else {
            // Criar Novo Usuario
            htmlNovoFormulario += "<form action=\"/usuario/insert\" method=\"POST\">\n" +
                           "<label>Nome:</label>\n" +
                           "<input type=\"text\" name=\"nome\" required>\n" +
                           "<label>Email:</label>\n" +
                           "<input type=\"email\" name=\"email\" required>\n" +
                           "<label>Senha:</label>\n" +
                           "<input type=\"password\" name=\"senha\" required>\n" +
                           "<button type=\"submit\" class=\"btn-insert\">Inserir Novo</button>\n" +
                           "</form>";
        }
        
        // Aqui realizamos INJEÇÃO de frontend. Trocamos a tag do "form.html" pelo bloco criado acima
        return formBase.replace("<UM-USUARIO>", htmlNovoFormulario);
    }

    // READ (Pegar Todos) - Renderiza a listagem no HTML e Retorna para Spark
    public Object getAll(Request request, Response response) {
        // null informa ao service que a interface lá de cima será a interface vazia de CREATE
        String htmlTratado = preencherFormulario(null); 
        String stringDasLinhasDaTabela = "";
        
        List<Usuario> listagem = usuarioDAO.getAll();
        for (Usuario u : listagem) {
            stringDasLinhasDaTabela += "<tr>\n" +
                      "  <td>" + u.getId() + "</td>\n" +
                      "  <td>" + u.getNome() + "</td>\n" +
                      "  <td>" + u.getEmail() + "</td>\n" +
                      "  <td>\n" +
                      "    <a href=\"/usuario/update/" + u.getId() + "\">[Editar]</a> \n" +
                      "    <a href=\"/usuario/delete/" + u.getId() + "\" style=\"color:red;\">[Excluir]</a>\n" +
                      "  </td>\n" +
                      "</tr>\n";
        }
        
        // Injenção para a tag <LISTAR-USUARIO> dentro da Tabela
        htmlTratado = htmlTratado.replace("<LISTAR-USUARIO>", stringDasLinhasDaTabela);
        return htmlTratado;
    }

    // CREATE ROUTE 
    public Object insert(Request request, Response response) {
        // o queryParams coleta o dado resgatado do "<input name=...>" no form
        String nome = request.queryParams("nome");
        String email = request.queryParams("email");
        String senha = request.queryParams("senha");

        Usuario u = new Usuario(-1, nome, email, senha);
        usuarioDAO.insert(u);
        
        // Redireciona o usuário para lista imediatamente para renderizar com atualizações
        response.redirect("/usuario/list");
        return "";
    }

    // SHOW UPDATE FORM - Carrega via Get o ID que desejamos editar e desenha na tela
    public Object getToUpdate(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id")); // Parâmetro de URL (ex: list/update/5)
        Usuario u = usuarioDAO.get(id);

        if (u != null) {
            String htmlTratado = preencherFormulario(u); // Desenha Form de Update no topo
            
            // Continua listando a tabela normalmente
            String linhas = "";
            for (Usuario listU : usuarioDAO.getAll()) {
                linhas += "<tr>\n" +
                          "  <td>" + listU.getId() + "</td>\n" +
                          "  <td>" + listU.getNome() + "</td>\n" +
                          "  <td>" + listU.getEmail() + "</td>\n" +
                          "  <td>\n" +
                          "    <a href=\"/usuario/update/" + listU.getId() + "\">[Editar]</a> \n" +
                          "    <a href=\"/usuario/delete/" + listU.getId() + "\" style=\"color:red;\">[Excluir]</a>\n" +
                          "  </td>\n" +
                          "</tr>\n";
            }
            htmlTratado = htmlTratado.replace("<LISTAR-USUARIO>", linhas);
            return htmlTratado;
        } else {
            response.redirect("/usuario/list");
            return "";
        }
    }

    // POST UPDATE ROUTE
    public Object update(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        Usuario u = usuarioDAO.get(id); // busca o objeto atual para preservarmos atributos que nao chegam
        
        if (u != null) {
            u.setNome(request.queryParams("nome"));
            u.setEmail(request.queryParams("email"));
            u.setSenha(request.queryParams("senha"));
            usuarioDAO.update(u);
        }
        
        response.redirect("/usuario/list");
        return "";
    }

    // POST DELETE ROUTE
    public Object delete(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        usuarioDAO.delete(id);
        
        response.redirect("/usuario/list");
        return "";
    }
}
