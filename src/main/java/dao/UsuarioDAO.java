package dao;

import model.Usuario;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Estende DAO (Possui acesso ao "conectar", e herda "conexao")
public class UsuarioDAO extends DAO {
    
    public UsuarioDAO() {
        super();
        conectar();
    }

    public void finalize() {
        close();
    }

    // CREATE (Inserir)
    public boolean insert(Usuario usuario) {
        boolean status = false;
        try {
            // Interrogações (?) substituem as posições que futuramente receberão os dados
            String sql = "INSERT INTO usuario (nome, email, senha) VALUES (?, ?, ?)";
            PreparedStatement st = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            st.setString(1, usuario.getNome());
            st.setString(2, usuario.getEmail());
            st.setString(3, usuario.getSenha());
            st.executeUpdate();
            
            // Tratamento didático de Sequence: Atualizamos nossa Entidade com ID gerado direto no DB
            ResultSet rs = st.getGeneratedKeys();
            if (rs.next()) {
                usuario.setId(rs.getInt(1));
            }
            st.close();
            status = true;
        } catch (SQLException u) {
            throw new RuntimeException(u);
        }
        return status;
    }

    // READ (Busca única por ID)
    public Usuario get(int id) {
        Usuario usuario = null;
        try {
            String sql = "SELECT * FROM usuario WHERE id = ?";
            PreparedStatement st = conexao.prepareStatement(sql);
            st.setInt(1, id);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                usuario = new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("email"), rs.getString("senha"));
            }
            st.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return usuario;
    }

    // READ (Busca ordenada geral)
    public List<Usuario> getOrderByField(String orderBy) {
        List<Usuario> usuarios = new ArrayList<Usuario>();
        try {
            // Em cenários de mercado não concatenamos valores sensíveis que vêm do user.
            // Para regras preestabelecidas assim internamente (como "id"), está perfeitamente seguro!
            String sql = "SELECT * FROM usuario ORDER BY " + orderBy;
            PreparedStatement st = conexao.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("email"), rs.getString("senha"));
                usuarios.add(u);
            }
            st.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return usuarios;
    }

    public List<Usuario> getAll() {
        return getOrderByField("id");
    }

    // UPDATE
    public boolean update(Usuario usuario) {
        boolean status = false;
        try {
            String sql = "UPDATE usuario SET nome = ?, email = ?, senha = ? WHERE id = ?";
            PreparedStatement st = conexao.prepareStatement(sql);
            st.setString(1, usuario.getNome());
            st.setString(2, usuario.getEmail());
            st.setString(3, usuario.getSenha());
            st.setInt(4, usuario.getId());
            st.executeUpdate();
            st.close();
            status = true;
        } catch (SQLException u) {
            throw new RuntimeException(u);
        }
        return status;
    }

    // DELETE (Exclusão)
    public boolean delete(int id) {
        boolean status = false;
        try {
            String sql = "DELETE FROM usuario WHERE id = ?";
            PreparedStatement st = conexao.prepareStatement(sql);
            st.setInt(1, id);
            st.executeUpdate();
            st.close();
            status = true;
        } catch (SQLException u) {
            throw new RuntimeException(u);
        }
        return status;
    }
}
