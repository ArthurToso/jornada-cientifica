import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { Decisao, SubmissaoNoHistorico } from '../../nucleo/modelos';
import { ConversaEtapa } from './conversa-etapa';

function versao(numero: number, decisao: Decisao | null): SubmissaoNoHistorico {
  let feedback = null;
  if (decisao !== null) {
    feedback = {
      id: `f${numero}`, submissaoId: `s${numero}`, professorId: 'p', decisao,
      comentario: 'Parecer.', avaliadoEm: '2026-09-20T10:00:00Z',
    };
  }
  return {
    id: `s${numero}`, numeroVersao: numero, formato: 'TEXTO_CURTO', conteudo: 'Texto.',
    tamanhoCaracteres: 6, arquivos: [], enviadaEm: '2026-09-19T10:00:00Z',
    valorDoMomento: false, feedback,
  };
}

describe('ConversaEtapa', () => {
  function desenhar(submissoes: SubmissaoNoHistorico[]): HTMLElement {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(ConversaEtapa);
    fixture.componentRef.setInput('submissoes', submissoes);
    fixture.componentRef.setInput('nomeAluno', 'Marina Alves');
    fixture.componentRef.setInput('nomeProfessor', 'Carlos Mendes');
    fixture.detectChanges();
    return fixture.nativeElement;
  }

  it('a resposta do professor vem recuada, com avatar roxo e caixa de revisao', () => {
    const tela = desenhar([versao(1, 'REVISAO_NECESSARIA')]);
    const falas: HTMLElement[] = Array.from(tela.querySelectorAll('.jc-conversa__fala'));

    expect(falas.length).toBe(2);
    expect(falas[0].querySelector('.jc-conversa__avatar--aluno')?.textContent?.trim()).toBe('MA');
    expect(falas[1].classList).toContain('jc-conversa__fala--resposta');
    expect(falas[1].querySelector('.jc-conversa__avatar--professor')?.textContent?.trim()).toBe('CM');
    expect(falas[1].querySelector('.jc-conversa__balao')?.classList).not.toContain(
      'jc-conversa__balao--aprovado',
    );
  });

  it('parecer de aprovacao ganha a caixa verde', () => {
    const tela = desenhar([versao(1, 'APROVADO')]);
    const resposta = tela.querySelector('.jc-conversa__fala--resposta .jc-conversa__balao');
    expect(resposta?.classList).toContain('jc-conversa__balao--aprovado');
  });

  it('versao sem parecer mostra o aviso de espera no lugar da resposta', () => {
    const tela = desenhar([versao(1, null)]);
    expect(tela.querySelector('.jc-conversa__fala--resposta')).toBeNull();
    expect(tela.querySelector('.jc-conversa__aguardando')?.textContent).toContain('Aguardando');
  });
});
