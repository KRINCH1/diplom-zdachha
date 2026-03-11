const courseContent = {
    java: {
        title: "Java разработка",
        content: `
            <h2>Java разработка</h2>
            <div class="course-section">
                <h3>Введение в Java</h3>
                <p>Java - это объектно-ориентированный язык программирования, разработанный компанией Sun Microsystems.</p>
                <div class="code-example">
                    <pre><code>
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
                    </code></pre>
                </div>
            </div>
        `
    },
    python: {
        title: "Python разработка",
        content: `
            <h2>Python разработка</h2>
            <div class="course-section">
                <h3>Введение в Python</h3>
                <p>Python - высокоуровневый язык программирования общего назначения.</p>
                <div class="code-example">
                    <pre><code>
def hello_world():
    print("Hello, World!")
    
hello_world()
                    </code></pre>
                </div>
            </div>
        `
    },
    // Добавьте контент для остальных курсов
};

function showCourseContent(courseId) {
    const modal = document.getElementById('courseModal');
    const content = document.getElementById('courseContent');
    const courseData = courseContent[courseId];
    
    if (courseData) {
        content.innerHTML = courseData.content;
        modal.style.display = 'block';
    }
}

// Закрытие модального окна
document.querySelector('.close-modal').addEventListener('click', () => {
    document.getElementById('courseModal').style.display = 'none';
});

// Закрытие модального окна при клике вне его
window.addEventListener('click', (event) => {
    const modal = document.getElementById('courseModal');
    if (event.target === modal) {
        modal.style.display = 'none';
    }
});
//объект courseContent, который содержит информацию о двух курсах: Java и Python