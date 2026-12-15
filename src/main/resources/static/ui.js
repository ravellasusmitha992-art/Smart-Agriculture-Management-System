(() => {
  const counters = document.querySelectorAll('.stats .stat strong');
  const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  if (reducedMotion || counters.length === 0) {
    return;
  }

  const formatter = new Intl.NumberFormat();
  const animateCounter = (element) => {
    const target = Number(element.textContent.trim().replace(/,/g, ''));

    if (!Number.isSafeInteger(target) || target <= 0) {
      return;
    }

    const duration = 850;
    let startTime;

    const update = (timestamp) => {
      if (startTime === undefined) {
        startTime = timestamp;
      }

      const progress = Math.min((timestamp - startTime) / duration, 1);
      const easedProgress = 1 - Math.pow(1 - progress, 3);
      element.textContent = formatter.format(Math.round(target * easedProgress));

      if (progress < 1) {
        window.requestAnimationFrame(update);
      }
    };

    element.textContent = '0';
    window.requestAnimationFrame(update);
  };

  if (!('IntersectionObserver' in window)) {
    counters.forEach(animateCounter);
    return;
  }

  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        observer.unobserve(entry.target);
        animateCounter(entry.target);
      }
    });
  }, { threshold: 0.4 });

  counters.forEach((counter) => observer.observe(counter));
})();
