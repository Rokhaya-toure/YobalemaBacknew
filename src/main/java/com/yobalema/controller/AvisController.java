package com.yobalema.controller;

import com.yobalema.dto.ApiMessage;
import com.yobalema.dto.AvisDto;
import com.yobalema.entity.Avis;
import com.yobalema.entity.User;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.AvisRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.util.Ids;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/avis")
@RequiredArgsConstructor
public class AvisController {

    private final AvisRepository avisRepository;
    private final CurrentUserService currentUser;

    @PostMapping
    @Transactional
    public ResponseEntity<AvisDto.Created> create(@Valid @RequestBody AvisDto.Request req) {
        User user = currentUser.require();
        Avis avis = new Avis();
        avis.setUtilisateur(user);
        avis.setVote(req.vote());
        avis.setCommentaire(req.commentaire());
        avis.setDate(LocalDate.now());
        avisRepository.save(avis);
        return ResponseEntity.status(201)
                .body(new AvisDto.Created("Avis créé avec succès", AvisDto.Response.from(avis)));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AvisDto.Response> list() {
        return avisRepository.findAll().stream().map(AvisDto.Response::from).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public AvisDto.Response show(@PathVariable Integer id) {
        return AvisDto.Response.from(find(id));
    }

    @PutMapping("/{id}")
    @Transactional
    public AvisDto.Created update(@PathVariable Integer id, @Valid @RequestBody AvisDto.Request req) {
        Avis avis = find(id);
        checkOwnerOrAdmin(avis);
        avis.setVote(req.vote());
        avis.setCommentaire(req.commentaire());
        avis.setDate(LocalDate.now());
        return new AvisDto.Created("Avis mis à jour avec succès", AvisDto.Response.from(avis));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ApiMessage delete(@PathVariable Integer id) {
        Avis avis = find(id);
        checkOwnerOrAdmin(avis);
        avisRepository.delete(avis);
        return new ApiMessage("Avis supprimé avec succès");
    }

    private Avis find(Integer id) {
        return avisRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Avis non trouvé"));
    }

    private void checkOwnerOrAdmin(Avis avis) {
        User me = currentUser.require();
        if (!Ids.same(me, avis.getUtilisateur()) && !currentUser.isAdmin(me)) {
            throw new ForbiddenException("Accès interdit");
        }
    }
}
