import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';

import { Dashboard } from './dashboard';
import { EstadoFase, FaseNaTrilha } from '../../../nucleo/modelos';

function fase(ordem: number, estado: EstadoFase, desbloqueada: boolean): FaseNaTrilha {
  return {
    id: `fase-${ordem}`,
    ordem,
    nome: `Fase ${ordem}`,
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 60,
    xpConclusao: 100,
    desbloqueada,
    estado,
    totalEtapas: 1,
    etapasAprovadas: 0,
  };
}

describe('Dashboard', () => {
  let tela: Dashboard;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(Dashboard).componentInstance;
    router = TestBed.inject(Router);
  });

  it('oferece revisitar a fase concluida', () => {
    expect(tela.rotuloDaAcao(fase(1, 'CONCLUIDA', true))).toBe('Revisitar');
  });

  it('nao chama de revisita a fase que ainda esta em andamento', () => {
    expect(tela.rotuloDaAcao(fase(2, 'EM_ANDAMENTO', true))).toBe('Abrir fase →');
    expect(tela.rotuloDaAcao(fase(2, 'NAO_INICIADA', true))).toBe('Abrir fase →');
  });

  it('revisitar abre a mesma tela da fase', () => {
    const navegar = spyOn(router, 'navigate');

    tela.abrirFase(fase(1, 'CONCLUIDA', true));

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-1']);
  });

  it('nao abre fase bloqueada', () => {
    const navegar = spyOn(router, 'navigate');

    tela.abrirFase(fase(3, 'NAO_INICIADA', false));

    expect(navegar).not.toHaveBeenCalled();
  });
});
