import { TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';

import { AuthService } from '../../nucleo/auth/auth-service';
import { BibliotecaService } from '../../nucleo/biblioteca-service';
import { MaterialBiblioteca } from '../../nucleo/modelos';
import { Biblioteca } from './biblioteca';

describe('Biblioteca', () => {
  it('mantém o resultado da busca mais recente quando respostas chegam fora de ordem', () => {
    const primeira = new Subject<MaterialBiblioteca[]>();
    const segunda = new Subject<MaterialBiblioteca[]>();
    const api = jasmine.createSpyObj<BibliotecaService>('BibliotecaService', ['buscar']);
    api.buscar.and.returnValues(primeira.asObservable(), segunda.asObservable());
    TestBed.configureTestingModule({
      providers: [
        { provide: BibliotecaService, useValue: api },
        { provide: AuthService, useValue: { papel: () => 'ALUNO' } },
      ],
    });
    const tela = TestBed.runInInjectionContext(() => new Biblioteca());
    const atual = { id: 'atual' } as MaterialBiblioteca;
    const antigo = { id: 'antigo' } as MaterialBiblioteca;

    tela.buscar();
    tela.termo.set('novo filtro');
    tela.buscar();
    segunda.next([atual]);
    primeira.next([antigo]);

    expect(tela.materiais()).toEqual([atual]);
  });
});
