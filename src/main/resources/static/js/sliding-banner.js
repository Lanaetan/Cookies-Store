document.addEventListener('DOMContentLoaded', () => {
    const track = document.getElementById('sliderTrack');
    const container = document.querySelector('.slider-container');
    const slides = document.querySelectorAll('.slide');
    const prevBtn = document.getElementById('prevBtn');
    const nextBtn = document.getElementById('nextBtn');

    let currentIndex = 0;
    let autoSlideInterval;

    // Drag/Swipe state variables
    let isDragging = false;
    let startX = 0;
    let currentTranslate = 0;
    let prevTranslate = 0;

    function updateSliderPosition() {
        track.style.transform = `translateX(-${currentIndex * 100}%)`;
        prevTranslate = -currentIndex * container.offsetWidth;
    }

    function moveNext() {
        currentIndex = (currentIndex + 1) % slides.length;
        updateSliderPosition();
    }

    // Timer Loop Logic
    function startAutoSlide() {
        stopAutoSlide();
        autoSlideInterval = setInterval(moveNext, 4000);
    }

    function stopAutoSlide() {
        clearInterval(autoSlideInterval);
    }

    // Button Events
    nextBtn.addEventListener('click', () => { moveNext(); startAutoSlide(); });
    prevBtn.addEventListener('click', () => {
        currentIndex = (currentIndex - 1 + slides.length) % slides.length;
        updateSliderPosition();
        startAutoSlide();
    });

    // Mouse Drag Implementations
    container.addEventListener('mousedown', (e) => {
        isDragging = true;
        startX = e.clientX;
        stopAutoSlide();
        track.style.transition = 'none';
    });

    container.addEventListener('mousemove', (e) => {
        if (!isDragging) return;
        const currentX = e.clientX;
        const diffX = currentX - startX;
        currentTranslate = prevTranslate + diffX;
        track.style.transform = `translateX(${currentTranslate}px)`;
    });

    function dragEnd() {
        if (!isDragging) return;
        isDragging = false;
        track.style.transition = 'transform 0.4s ease-out';

        const movedBy = currentTranslate - prevTranslate;

        if (movedBy < -100 && currentIndex < slides.length - 1) currentIndex++;
        if (movedBy > 100 && currentIndex > 0) currentIndex--;

        updateSliderPosition();
        startAutoSlide();
    }

    container.addEventListener('mouseup', dragEnd);
    container.addEventListener('mouseleave', dragEnd);

    if (slides.length > 0) {
        startAutoSlide();
    }
});