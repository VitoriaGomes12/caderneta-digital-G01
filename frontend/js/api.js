
const API_URL = "http://localhost:7070/api";

// Função geral para comunicar com o backend
async function requisicaoAPI(endpoint, opcoes = {}) {
    try {
        const resposta = await fetch(`${API_URL}${endpoint}`, {
            ...opcoes,
            headers: {
                "Content-Type": "application/json",
                ...opcoes.headers
            }
        });

        const tipo = resposta.headers.get("content-type") || "";

        const dados = tipo.includes("application/json")
            ? await resposta.json()
            : await resposta.text();

        if (!resposta.ok) {
            throw new Error(
                dados.erro || dados || `Erro HTTP: ${resposta.status}`
            );
        }

        return dados;

    } catch (erro) {
        console.error("Erro na comunicação com a API:", erro);
        throw erro;
    }
}

// Verificar servidor
async function verificarServidor() {
    return await requisicaoAPI("/saude");
}

// Verificar base de dados
async function verificarBaseDados() {
    return await requisicaoAPI("/bd");
}

// LISTAR CURSOS
async function listarCursos() {
    return await requisicaoAPI("/cursos");
}

// CADASTRAR CURSO
async function cadastrarCurso(nome) {
    return await requisicaoAPI("/cursos", {
        method: "POST",
        body: JSON.stringify({ nome })
    });
}

// ACTUALIZAR CURSO
async function atualizarCurso(id, nome) {
    return await requisicaoAPI(`/cursos/${id}`, {
        method: "PUT",
        body: JSON.stringify({ nome })
    });
}

// ELIMINAR CURSO
async function eliminarCurso(id) {
    return await requisicaoAPI(`/cursos/${id}`, {
        method: "DELETE"
    });
}

async function listarAlunos(){
    return await requisicaoAPI(`/alunos`,{
        method: "GET"
    });
}

async function listarTurmas(){
    return await requisicaoAPI(`/turmas`,{
        method:"GET"
    });
}