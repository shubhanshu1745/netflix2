/**
 * Lazy Load Image Directive
 * Lazy loads images using Intersection Observer
 */
import { Directive, ElementRef, Input, OnInit, OnDestroy, inject } from '@angular/core';

@Directive({
  selector: '[appLazyLoad]',
  standalone: true
})
export class LazyLoadImageDirective implements OnInit, OnDestroy {
  @Input('appLazyLoad') src!: string;
  @Input() placeholder = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7';
  
  private el = inject(ElementRef);
  private observer?: IntersectionObserver;
  
  ngOnInit(): void {
    const img = this.el.nativeElement as HTMLImageElement;
    img.src = this.placeholder;
    
    if ('IntersectionObserver' in window) {
      this.observer = new IntersectionObserver(entries => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            img.src = this.src;
            this.observer?.unobserve(img);
          }
        });
      }, { rootMargin: '50px' });
      
      this.observer.observe(img);
    } else {
      // Fallback for older browsers
      img.src = this.src;
    }
  }
  
  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
