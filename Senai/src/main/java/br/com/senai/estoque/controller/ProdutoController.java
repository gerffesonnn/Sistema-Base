package br.com.senai.estoque.controller;

import br.com.senai.estoque.model.Produto;
import br.com.senai.estoque.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;

    @GetMapping("/")
    public String listarProdutos(@RequestParam(required = false) String busca, Model model) {
        List<Produto> produtos = busca != null && !busca.isBlank()
                ? produtoRepository.findByNomeContainingIgnoreCase(busca)
                : produtoRepository.findAll();

        double valorTotalGeral = produtos.stream()
                .mapToDouble(Produto::calcularValorTotalEstoque)
                .sum();

        model.addAttribute("produtos", produtos);
        model.addAttribute("novoProduto", new Produto());
        model.addAttribute("busca", busca);
        model.addAttribute("valorTotalGeral", valorTotalGeral);
        return "index";
    }

    @PostMapping("/salvar")
    public String salvarProduto(@ModelAttribute("novoProduto") Produto produto) {
        produtoRepository.save(produto);
        return "redirect:/";
    }

    @GetMapping("/adicionar/{id}")
    public String adicionarEstoque(@PathVariable Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        produto.adicionarEstoque(1);
        produtoRepository.save(produto);
        return "redirect:/";
    }

    @GetMapping("/remover/{id}")
    public String removerEstoque(@PathVariable Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        produto.removerEstoque(1);
        produtoRepository.save(produto);
        return "redirect:/";
    }

    @GetMapping("/excluir/{id}")
    public String excluirProduto(@PathVariable Long id) {
        produtoRepository.deleteById(id);
        return "redirect:/";
    }
}
