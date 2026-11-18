import { TestBed } from '@angular/core/testing';
import { ToastService } from './toast.service';

describe('ToastService', () => {
  let service: ToastService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [ToastService] });
    service = TestBed.inject(ToastService);
  });

  it('should start empty', () => {
    expect(service.toasts()).toEqual([]);
  });

  it('should add a success toast', () => {
    service.success('done');
    expect(service.toasts().length).toBe(1);
    expect(service.toasts()[0].type).toBe('success');
    expect(service.toasts()[0].message).toBe('done');
  });

  it('should add an error toast', () => {
    service.error('boom');
    expect(service.toasts()[0].type).toBe('error');
  });

  it('should dismiss by id', () => {
    service.info('a');
    service.info('b');
    const id = service.toasts()[0].id;
    service.dismiss(id);
    expect(service.toasts().some((t) => t.id === id)).toBeFalse();
  });
});
